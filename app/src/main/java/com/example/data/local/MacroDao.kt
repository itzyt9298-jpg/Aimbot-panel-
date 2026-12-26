package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExecutionLogEntry
import com.example.data.model.MacroProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface MacroDao {
  @Query("SELECT * FROM macro_profiles ORDER BY isEnabled DESC, updatedAt DESC")
  fun observeProfiles(): Flow<List<MacroProfile>>

  @Query("SELECT COUNT(*) FROM macro_profiles") suspend fun countProfiles(): Int

  @Query("SELECT * FROM macro_profiles WHERE id = :id LIMIT 1")
  suspend fun getProfileById(id: Long): MacroProfile?

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertProfile(profile: MacroProfile): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfiles(profiles: List<MacroProfile>)

  @Update suspend fun updateProfile(profile: MacroProfile)

  @Query("UPDATE macro_profiles SET isEnabled = :enabled, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setProfileEnabled(id: Long, enabled: Boolean, updatedAt: Long)

  @Query("DELETE FROM macro_profiles WHERE id = :id") suspend fun deleteProfileById(id: Long)

  @Query("DELETE FROM macro_profiles") suspend fun deleteAllProfiles()

  @Query("SELECT * FROM execution_logs ORDER BY timestamp DESC LIMIT 25")
  fun observeRecentLogs(): Flow<List<ExecutionLogEntry>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(entry: ExecutionLogEntry)

  @Query("DELETE FROM execution_logs") suspend fun clearLogs()
}
