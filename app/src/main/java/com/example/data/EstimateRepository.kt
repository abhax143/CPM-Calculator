package com.example.data

import kotlinx.coroutines.flow.Flow

class EstimateRepository(private val estimateDao: EstimateDao) {
    val allEstimates: Flow<List<Estimate>> = estimateDao.getAllEstimates()

    suspend fun insert(estimate: Estimate) {
        estimateDao.insertEstimate(estimate)
    }

    suspend fun deleteById(id: Int) {
        estimateDao.deleteEstimateById(id)
    }

    suspend fun clearAll() {
        estimateDao.clearAllEstimates()
    }
}
