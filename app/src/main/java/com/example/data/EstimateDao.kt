package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EstimateDao {
    @Query("SELECT * FROM estimates ORDER BY timestamp DESC")
    fun getAllEstimates(): Flow<List<Estimate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstimate(estimate: Estimate)

    @Query("DELETE FROM estimates WHERE id = :id")
    suspend fun deleteEstimateById(id: Int)

    @Query("DELETE FROM estimates")
    suspend fun clearAllEstimates()
}
