package com.example.mytube.model

/**
 * Kategoria filmów z YouTube. Odpowiada tabeli `category`.
 */
data class Category(
    val id: Long,
    val name: String,
    val isSelected: Boolean
)
