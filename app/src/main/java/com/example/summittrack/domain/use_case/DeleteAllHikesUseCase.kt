package com.example.summittrack.domain.use_case

import com.example.summittrack.domain.repository.HikeRepository
import javax.inject.Inject

class DeleteAllHikesUseCase @Inject constructor(
    private val repository: HikeRepository
) {
    suspend fun execute() {
        repository.deleteAllHikes()
    }
}
