// /app/src/main/java/com/example/activity4_calibjo/model/Player.kt
package com.example.activity4_calibjo.model

class Player : Character(
    name = "Hero",
    maxHealth = 200,
    baseAttack = 45,
    baseDefense = 10,
    critChance = 0.15 // Player has a slightly higher crit chance
)