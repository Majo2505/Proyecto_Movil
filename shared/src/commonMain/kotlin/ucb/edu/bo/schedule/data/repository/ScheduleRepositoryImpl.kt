package ucb.edu.bo.schedule.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.schedule.data.dao.ClassSessionDao
import ucb.edu.bo.schedule.data.mapper.toEntity
import ucb.edu.bo.schedule.data.mapper.toModel
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.repository.ScheduleRepository

class ScheduleRepositoryImpl(private val dao: ClassSessionDao) : ScheduleRepository {

    override fun observe(userId: String): Flow<List<ClassSession>> =
        dao.observe(userId).map { list -> list.map { it.toModel() } }

    override suspend fun getAll(userId: String): Result<List<ClassSession>> =
        safeCall { dao.getAll(userId).map { it.toModel() } }

    override suspend fun add(userId: String, sessions: List<ClassSession>): Result<Unit> = safeCall {
        if (sessions.isNotEmpty()) dao.insertAll(sessions.map { it.toEntity(userId) })
    }

    override suspend fun delete(id: Long): Result<Unit> = safeCall { dao.deleteById(id) }
}
