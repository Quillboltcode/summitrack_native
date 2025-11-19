package com.example.summittrack.domain.use_case

import android.util.Patterns
import java.util.Date
import javax.inject.Inject

class ValidateHike @Inject constructor() {
    fun execute(name: String, location: String, date: Date?, length: String): ValidationResult {
        if (name.isBlank()) {
            return ValidationResult(successful = false, errorMessage = "Hike name cannot be empty.")
        }
        if (location.isBlank()) {
            return ValidationResult(successful = false, errorMessage = "Location cannot be empty.")
        }
        if (date == null) {
            return ValidationResult(successful = false, errorMessage = "Please select a date.")
        }
        val lengthDouble = length.toDoubleOrNull()
        if (lengthDouble == null || lengthDouble <= 0) {
            return ValidationResult(successful = false, errorMessage = "Please enter a valid length.")
        }
        return ValidationResult(successful = true)
    }


}
