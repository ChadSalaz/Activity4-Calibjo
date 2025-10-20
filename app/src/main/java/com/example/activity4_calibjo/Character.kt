// /app/src/main/java/com/example/activity4_calibjo/model/Character.kt
package com.example.activity4_calibjo.model

import kotlinx.coroutines.delay
import java.util.UUID // <-- 1. ADD THIS IMPORT
import kotlin.random.Random

abstract class Character(
    val id: UUID = UUID.randomUUID(), // <-- 2. ADD THIS LINE
    val name: String,
    val maxHealth: Int,
    val baseAttack: Int,
    val baseDefense: Int,
    val critChance: Double = 0.1, // 10% critical chance
    val critMultiplier: Double = 1.5 // 150% damage on crit
) {
    var currentHealth: Int = maxHealth
    var defenseBuff: Int = 0
        private set

    // ... (All other functions in this file are correct and do not need to change) ...

    fun applyDamage(amount: Int): Int {
        val totalDefense = baseDefense + defenseBuff
        val damageTaken = (amount - totalDefense).coerceAtLeast(1)
        currentHealth = (currentHealth - damageTaken).coerceAtLeast(0)
        return damageTaken
    }

    fun heal(amount: Int): Int {
        val amountHealed = (currentHealth + amount).coerceAtMost(maxHealth) - currentHealth
        currentHealth += amountHealed
        return amountHealed
    }

    fun calculateAttack(): Pair<Int, Boolean> {
        val baseDmg = (baseAttack * Random.nextDouble(0.8, 1.2)).toInt()
        return if (Random.nextDouble(0.0, 1.0) < critChance) {
            ((baseDmg * critMultiplier).toInt() to true)
        } else {
            (baseDmg to false)
        }
    }

    suspend fun applyBlockBuff(buffAmount: Int, duration: Long) {
        defenseBuff = buffAmount
        delay(duration)
        defenseBuff = 0
    }

    fun isAlive(): Boolean = currentHealth > 0

    fun reset() {
        currentHealth = maxHealth
        defenseBuff = 0
    }
}