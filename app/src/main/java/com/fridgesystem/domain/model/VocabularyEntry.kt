package com.fridgesystem.domain.model

data class VocabularyEntry(
    val term: String,
    val usageCount: Int,
    val locations: List<String>
)
