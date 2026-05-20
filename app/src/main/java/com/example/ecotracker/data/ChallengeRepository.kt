package com.example.ecotracker.data

import kotlinx.coroutines.flow.Flow

class ChallengeRepository(private val dao: ChallengeDao) {

    val allChallenges: Flow<List<Challenge>> = dao.getAllChallenges()

    /** Inserts the default challenge set the first time the app runs. */
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(DefaultChallenges.list)
        }
    }

    suspend fun setCompleted(challenge: Challenge, completed: Boolean) {
        dao.update(
            challenge.copy(
                isCompleted = completed,
                completedAt = if (completed) System.currentTimeMillis() else null,
            )
        )
    }
}
