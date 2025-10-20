// /app/src/main/java/com/example/activity4_calibjo/viewmodel/GameViewModel.kt
package com.example.activity4_calibjo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activity4_calibjo.model.Enemy
import com.example.activity4_calibjo.model.Player
import com.example.activity4_calibjo.model.Skill
import com.example.activity4_calibjo.model.SkillResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {

    // == Character & Skill Definitions ==
    private val player = Player()
    private val enemy = Enemy()

    // Skill definitions (name, cooldown)
    private val playerAttackSkill = Skill("p_atk", "Attack", 3000L)
    private val playerBlockSkill = Skill("p_blk", "Block", 10000L)
    private val playerHealSkill = Skill("p_heal", "Heal", 8000L)

    private val enemyAttackSkill = Skill("e_atk", "Attack", 4000L)
    private val enemyBlockSkill = Skill("e_blk", "Block", 12000L)
    private val enemyHealSkill = Skill("e_heal", "Heal", 10000L)

    // == Coroutine Job Management ==
    private val skillJobs = mutableListOf<Job>()

    // == Game State ==
    private val _isGameRunning = MutableStateFlow(false)
    val isGameRunning: StateFlow<Boolean> = _isGameRunning

    // == Player State ==
    private val _playerHealth = MutableStateFlow(player.maxHealth)
    val playerHealth: StateFlow<Int> = _playerHealth

    val playerMaxHealth: Int = player.maxHealth

    // == Enemy State ==
    private val _enemyHealth = MutableStateFlow(enemy.maxHealth)
    val enemyHealth: StateFlow<Int> = _enemyHealth

    val enemyMaxHealth: Int = enemy.maxHealth

    // == Cooldown States (Remaining Time) ==
    private val _playerAttackRemaining = MutableStateFlow(0L)
    val playerAttackRemaining: StateFlow<Long> = _playerAttackRemaining

    private val _playerBlockRemaining = MutableStateFlow(0L)
    val playerBlockRemaining: StateFlow<Long> = _playerBlockRemaining

    private val _playerHealRemaining = MutableStateFlow(0L)
    val playerHealRemaining: StateFlow<Long> = _playerHealRemaining

    private val _enemyAttackRemaining = MutableStateFlow(0L)
    val enemyAttackRemaining: StateFlow<Long> = _enemyAttackRemaining

    private val _enemyBlockRemaining = MutableStateFlow(0L)
    val enemyBlockRemaining: StateFlow<Long> = _enemyBlockRemaining

    private val _enemyHealRemaining = MutableStateFlow(0L)
    val enemyHealRemaining: StateFlow<Long> = _enemyHealRemaining

    // == Combat Log ==
    private val _combatLog = MutableStateFlow<List<String>>(emptyList())
    val combatLog: StateFlow<List<String>> = _combatLog

    init {
        resetGame()
    }

    /**
     * Resets the game to its initial state and starts the skill timers.
     */
    fun resetGame() {
        stopAllTimers()

        player.reset()
        enemy.reset()

        _playerHealth.value = player.maxHealth
        _enemyHealth.value = enemy.maxHealth
        _combatLog.value = listOf("Battle Started! ${player.name} vs. ${enemy.name}.")
        _isGameRunning.value = true

        // Start all skill loops
        startSkillTimer(playerAttackSkill, _playerAttackRemaining) { onPlayerAttack() }
        startSkillTimer(playerBlockSkill, _playerBlockRemaining) { onPlayerBlock() }
        startSkillTimer(playerHealSkill, _playerHealRemaining) { onPlayerHeal() }

        startSkillTimer(enemyAttackSkill, _enemyAttackRemaining) { onEnemyAttack() }
        startSkillTimer(enemyBlockSkill, _enemyBlockRemaining) { onEnemyBlock() }
        startSkillTimer(enemyHealSkill, _enemyHealRemaining) { onEnemyHeal() }
    }

    /**
     * Stops all running skill coroutines.
     */
    private fun stopAllTimers() {
        _isGameRunning.value = false
        skillJobs.forEach { it.cancel() }
        skillJobs.clear()
    }

    /**
     * The main timer loop for a single skill.
     * @param skill The skill's static data (name, cooldown).
     * @param remainingTimeState The MutableStateFlow to update with the remaining time.
     * @param onSkillReady A lambda function to execute when the timer hits 0.
     */
    private fun startSkillTimer(
        skill: Skill,
        remainingTimeState: MutableStateFlow<Long>,
        onSkillReady: suspend () -> SkillResult
    ) {
        val job = viewModelScope.launch {
            // Add a small initial random delay to stagger skills
            delay(Random.nextLong(0, 1000))

            while (isActive && _isGameRunning.value) {
                var remaining = skill.cooldown
                remainingTimeState.value = remaining

                // Countdown loop
                while (remaining > 0) {
                    delay(100L) // Update every 100ms
                    if (!_isGameRunning.value) return@launch // Stop if game ended
                    remaining -= 100L
                    remainingTimeState.value = remaining
                }

                // Cooldown finished, trigger skill
                if (_isGameRunning.value) {
                    val result = onSkillReady()
                    processSkillResult(result)
                }

                // Check for game over *after* skill execution
                if (!player.isAlive() || !enemy.isAlive()) {
                    endGame()
                }
            }
        }
        skillJobs.add(job)
    }

    /**
     * Processes the SkillResult, updates state, and adds to the combat log.
     */
    private fun processSkillResult(result: SkillResult) {
        val logMessage = when (result) {
            is SkillResult.Damage -> {
                _enemyHealth.value = enemy.currentHealth
                _playerHealth.value = player.currentHealth
                val critText = if (result.isCritical) " (CRITICAL HIT!)" else ""
                "${result.targetName} takes ${result.amount} damage!$critText"
            }
            is SkillResult.Heal -> {
                _enemyHealth.value = enemy.currentHealth
                _playerHealth.value = player.currentHealth
                "${result.targetName} heals for ${result.amount} HP."
            }
            is SkillResult.Buff -> {
                result.message
            }
            is SkillResult.Message -> result.message
            is SkillResult.NoOp -> null
        }
        logMessage?.let { addLog(it) }
    }

    private fun addLog(message: String) {
        // Adds the new message to the top of the list
        _combatLog.value = listOf(message) + _combatLog.value.take(20) // Keep last 20 messages
    }

    private fun endGame() {
        if (_isGameRunning.value) { // Ensure it only runs once
            _isGameRunning.value = false
            stopAllTimers()
            val winner = if (player.isAlive()) player.name else enemy.name
            addLog("--- Battle Over! $winner wins! ---")
        }
    }

    // == Player Skill Logic ==
    private suspend fun onPlayerAttack(): SkillResult {
        val (damage, isCritical) = player.calculateAttack()
        val damageTaken = enemy.applyDamage(damage)
        return SkillResult.Damage(enemy.name, damageTaken, isCritical)
    }

    private suspend fun onPlayerHeal(): SkillResult {
        val healAmount = (player.maxHealth * 0.25).toInt() // Heals 25% max HP
        val healed = player.heal(healAmount)
        return if (healed > 0) {
            SkillResult.Heal(player.name, healed)
        } else SkillResult.Message("${player.name} is already at full health.")
    }

    private suspend fun onPlayerBlock(): SkillResult {
        // Apply a buff that adds 20 defense for 3 seconds
        val buffAmount = 20
        viewModelScope.launch {
            player.applyBlockBuff(buffAmount, 3000L)
        }
        return SkillResult.Buff(player.name, "${player.name} raises their shield! (+20 DEF)")
    }

    // == Enemy Skill Logic ==
    private suspend fun onEnemyAttack(): SkillResult {
        val (damage, isCritical) = enemy.calculateAttack()
        val damageTaken = player.applyDamage(damage)
        return SkillResult.Damage(player.name, damageTaken, isCritical)
    }

    private suspend fun onEnemyHeal(): SkillResult {
        // Enemy only heals if below 50% HP
        if (enemy.currentHealth < enemy.maxHealth * 0.5) {
            val healAmount = (enemy.maxHealth * 0.20).toInt() // Heals 20% max HP
            val healed = enemy.heal(healAmount)
            return SkillResult.Heal(enemy.name, healed)
        }
        return SkillResult.NoOp // Didn't need to heal
    }

    private suspend fun onEnemyBlock(): SkillResult {
        // Enemy only blocks if below 70% HP
        if (enemy.currentHealth < enemy.maxHealth * 0.7) {
            val buffAmount = 10
            viewModelScope.launch {
                enemy.applyBlockBuff(buffAmount, 3000L)
            }
            return SkillResult.Buff(enemy.name, "${enemy.name} braces for impact! (+10 DEF)")
        }
        return SkillResult.NoOp // Didn't need to block
    }
}