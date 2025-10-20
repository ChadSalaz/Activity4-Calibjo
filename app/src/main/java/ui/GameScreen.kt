// /app/src/main/java/com/example/activity4_calibjo/ui/GameScreen.kt
package com.example.activity4_calibjo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Bolt // This import is correct
import androidx.compose.material3.* // This imports HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.activity4_calibjo.viewmodel.GameViewModel
import kotlinx.coroutines.launch

// Helper extension function as requested
fun Double.format(digits: Int): String = "%.${digits}f".format(this)

/**
 * Main game screen composable.
 */
@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    // Collect all states from the ViewModel
    val playerHealth by viewModel.playerHealth.collectAsState()
    val enemyHealth by viewModel.enemyHealth.collectAsState()
    val playerMaxHealth = viewModel.playerMaxHealth
    val enemyMaxHealth = viewModel.enemyMaxHealth
    val isGameRunning by viewModel.isGameRunning.collectAsState()

    // Cooldown states
    val playerAttackCD by viewModel.playerAttackRemaining.collectAsState()
    val playerBlockCD by viewModel.playerBlockRemaining.collectAsState()
    val playerHealCD by viewModel.playerHealRemaining.collectAsState()
    val enemyAttackCD by viewModel.enemyAttackRemaining.collectAsState()
    val enemyBlockCD by viewModel.enemyBlockRemaining.collectAsState()
    val enemyHealCD by viewModel.enemyHealRemaining.collectAsState()

    // Combat log state
    val combatLog by viewModel.combatLog.collectAsState()
    val logListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to top of log when a new message arrives
    LaunchedEffect(combatLog) {
        if (combatLog.isNotEmpty()) {
            coroutineScope.launch {
                logListState.animateScrollToItem(0)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with Reset Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RPG Battle Sim",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { viewModel.resetGame() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset Game")
                    Spacer(Modifier.width(8.dp))
                    Text("Reset")
                }
            }

            Spacer(Modifier.height(16.dp))

            // Character Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Player Card
                CharacterCard(
                    name = "Hero",
                    currentHp = playerHealth,
                    maxHp = playerMaxHealth,
                    cardColor = MaterialTheme.colorScheme.primaryContainer,
                    hpBarColor = MaterialTheme.colorScheme.primary,
                    attackCooldown = (playerAttackCD / 1000.0).format(1),
                    blockCooldown = (playerBlockCD / 1000.0).format(1),
                    healCooldown = (playerHealCD / 1000.0).format(1),
                    isReady = !isGameRunning
                )

                // Enemy Card
                CharacterCard(
                    name = "Enemy",
                    currentHp = enemyHealth,
                    maxHp = enemyMaxHealth,
                    cardColor = MaterialTheme.colorScheme.errorContainer,
                    hpBarColor = MaterialTheme.colorScheme.error,
                    attackCooldown = (enemyAttackCD / 1000.0).format(1),
                    blockCooldown = (enemyBlockCD / 1000.0).format(1),
                    healCooldown = (enemyHealCD / 1000.0).format(1),
                    isReady = !isGameRunning
                )
            }

            Spacer(Modifier.height(24.dp))

            // Combat Log
            Text(
                text = "Combat Log",
                style = MaterialTheme. typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                LazyColumn(
                    modifier = Modifier.padding(12.dp),
                    state = logListState,
                    reverseLayout = true // New items appear at the top
                ) {
                    items(combatLog) { logEntry ->
                        Text(
                            text = logEntry,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        // --- THIS IS THE FIX ---
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/**
 * A UI card for displaying a character's status and skill cooldowns.
 */
@Composable
fun CharacterCard(
    name: String,
    currentHp: Int,
    maxHp: Int,
    cardColor: Color,
    hpBarColor: Color,
    attackCooldown: String,
    blockCooldown: String,
    healCooldown: String,
    isReady: Boolean // Used to show "Ready" or the timer
) {
    // Animate the progress bar value
    val animatedProgress by animateFloatAsState(
        targetValue = currentHp.toFloat() / maxHp.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "hpProgress"
    )

    Card(
        modifier = Modifier.width(160.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            // Animated HP Bar
            Box(contentAlignment = Alignment.Center) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    color = hpBarColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "$currentHp / $maxHp",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Cooldowns
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CooldownIndicator(
                    icon = Icons.Default.Bolt, // This is correct
                    name = "Attack",
                    cooldown = attackCooldown,
                    isReady = isReady || attackCooldown == "0.0"
                )
                CooldownIndicator(
                    icon = Icons.Default.Security,
                    name = "Block",
                    cooldown = blockCooldown,
                    isReady = isReady || blockCooldown == "0.0"
                )
                CooldownIndicator(
                    icon = Icons.Default.Favorite,
                    name = "Heal",
                    cooldown = healCooldown,
                    isReady = isReady || healCooldown == "0.0"
                )
            }
        }
    }
}

/**
 * A small row component for displaying a single skill's cooldown.
 */
@Composable
fun CooldownIndicator(
    icon: ImageVector,
    name: String,
    cooldown: String,
    isReady: Boolean
) {
    val readyColor = MaterialTheme.colorScheme.primary
    val cooldownColor = MaterialTheme.colorScheme.onSurfaceVariant

    // Animate color based on ready state
    val color by animateColorAsState(
        targetValue = if (isReady) readyColor else cooldownColor,
        animationSpec = tween(200),
        label = "cooldownColor"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = name,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$name:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = if (isReady) "Ready!" else "${cooldown}s",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = color,
            fontFamily = FontFamily.Monospace
        )
    }
}