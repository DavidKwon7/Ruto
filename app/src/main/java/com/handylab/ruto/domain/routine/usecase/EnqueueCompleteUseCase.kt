package com.handylab.ruto.domain.routine.usecase

import com.handylab.ruto.domain.routine.RoutineRepository
import java.time.Instant
import javax.inject.Inject

class EnqueueCompleteUseCase @Inject constructor(
    private val repository: RoutineRepository,
) {
    suspend operator fun invoke(routineId: String, completedAt: Instant) =
        repository.enqueueComplete(routineId, completedAt)
}
