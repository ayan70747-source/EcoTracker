package com.example.ecotracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {

    @Insert
    suspend fun insertAll(challenges: List<Challenge>)

    @Update
    suspend fun update(challenge: Challenge)

    @Query("SELECT * FROM challenges ORDER BY isCompleted ASC, id ASC")
    fun getAllChallenges(): Flow<List<Challenge>>

    @Query("SELECT COUNT(*) FROM challenges")
    suspend fun count(): Int
}
