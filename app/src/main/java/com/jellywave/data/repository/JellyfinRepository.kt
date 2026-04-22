package com.jellywave.data.repository

import com.jellywave.data.database.ServerDao
import com.jellywave.data.database.UserDao
import com.jellywave.data.entity.ServerEntity
import com.jellywave.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import java.util.UUID

interface JellyfinRepository {
    suspend fun addServer(server: ServerEntity)
    suspend fun updateServer(server: ServerEntity)
    suspend fun removeServer(server: ServerEntity)
    fun getAllServers(): Flow<List<ServerEntity>>
    fun getActiveServer(): Flow<ServerEntity?>

    suspend fun addUser(user: UserEntity)
    suspend fun updateUser(user: UserEntity)
    suspend fun removeUser(user: UserEntity)
    fun getUsersByServer(serverId: UUID): Flow<List<UserEntity>>
    fun getActiveUser(): Flow<UserEntity?>
}

class JellyfinRepositoryImpl @Inject constructor(
    private val serverDao: ServerDao,
    private val userDao: UserDao
) : JellyfinRepository {

    override suspend fun addServer(server: ServerEntity) {
        serverDao.insert(server)
    }

    override suspend fun updateServer(server: ServerEntity) {
        serverDao.update(server)
    }

    override suspend fun removeServer(server: ServerEntity) {
        serverDao.delete(server)
    }

    override fun getAllServers(): Flow<List<ServerEntity>> {
        return serverDao.getAllServers()
    }

    override fun getActiveServer(): Flow<ServerEntity?> {
        return serverDao.getActiveServer()
    }

    override suspend fun addUser(user: UserEntity) {
        userDao.insert(user)
    }

    override suspend fun updateUser(user: UserEntity) {
        userDao.update(user)
    }

    override suspend fun removeUser(user: UserEntity) {
        userDao.delete(user)
    }

    override fun getUsersByServer(serverId: UUID): Flow<List<UserEntity>> {
        return userDao.getUsersByServer(serverId)
    }

    override fun getActiveUser(): Flow<UserEntity?> {
        return userDao.getActiveUser()
    }
}
