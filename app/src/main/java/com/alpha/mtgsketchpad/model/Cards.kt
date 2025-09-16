package com.alpha.mtgsketchpad.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class Cards(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val castingCost: String,
    val cardType: String,
    val rules: String,
    val additonalRules: List<String>,
    val power: String,
    val toughness: String,
    val category: String
)