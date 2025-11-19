package com.example.summittrack.domain.use_case

import com.example.summittrack.domain.use_case.ValidationResult

class ValidateObservation {
    fun execute(observation: String): ValidationResult {
        if (observation.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "The observation can't be blank."
            )
        }
        return ValidationResult(successful = true)
    }
}