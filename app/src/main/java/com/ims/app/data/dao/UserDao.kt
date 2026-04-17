package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.EmploymentStatus
import com.ims.app.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :id LIMIT 1")
    suspend fun getById(id: Int): UserEntity?

    @Query("SELECT * FROM users")
    fun getAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllOnce(): List<UserEntity>

    @Query("UPDATE users SET employmentStatus = :status WHERE userId = :userId")
    suspend fun updateEmploymentStatus(userId: Int, status: EmploymentStatus)

    @Query("""
        SELECT * FROM users
        WHERE (:query = '' OR name LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%')
          AND (:role = '' OR role = :role)
          AND (:department = '' OR department = :department)
          AND (:status = '' OR employmentStatus = :status)
        ORDER BY name ASC
    """)
    fun searchUsers(
        query: String = "",
        role: String = "",
        department: String = "",
        status: String = ""
    ): Flow<List<UserEntity>>
}
