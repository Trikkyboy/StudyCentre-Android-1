package com.studycentre.app.data.dao

import androidx.room.*
import com.studycentre.app.data.entities.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: Long): Member?

    @Query("SELECT * FROM members WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%'")
    fun searchMembers(query: String): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE feeDueDate < :now AND isActive = 1 ORDER BY feeDueDate ASC")
    fun getMembersWithDuesBefore(now: Long): Flow<List<Member>>

    @Insert
    suspend fun insertMember(member: Member): Long

    @Insert
    suspend fun insertAll(members: List<Member>)

    @Query("DELETE FROM members")
    suspend fun clearAll()

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)
}
