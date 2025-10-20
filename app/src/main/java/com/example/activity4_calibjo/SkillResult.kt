// /app/src/main/java/com/example/activity4_calibjo/model/SkillResult.kt
package com.example.activity4_calibjo.model

/**
 * Represents the outcome of a skill action to be processed by the ViewModel.
 */
sealed class SkillResult {
    data class Damage(
        val targetName: String,
        val amount: Int,
        val isCritical: Boolean = false
    ) : SkillResult()

    data class Heal(
        val targetName: String,
        val amount: Int
    ) : SkillResult()

    data class Buff(
        val targetName: String,
        val message: String
    ) : SkillResult()

    data class Message(val message: String) : SkillResult()
    object NoOp : SkillResult() // Represents a failed action or no result
}