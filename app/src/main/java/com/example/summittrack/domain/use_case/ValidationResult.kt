package com.example.summittrack.domain.use_case

data class ValidationResult(
    val successful: Boolean,
    val errorMessage: String? = null
)
