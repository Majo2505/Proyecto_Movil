package ucb.edu.bo.schedule.domain.repository

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.schedule.domain.model.ClassSession

interface ScheduleRepository {
    fun observe(userId: String): Flow<List<ClassSession>>

    suspend fun getAll(userId: String): Result<List<ClassSession>>

    suspend fun add(userId: String, sessions: List<ClassSession>): Result<Unit>

    suspend fun delete(id: Long): Result<Unit>
}
