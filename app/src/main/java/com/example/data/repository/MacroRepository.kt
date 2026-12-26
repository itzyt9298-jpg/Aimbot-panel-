package com.example.data.repository

import com.example.data.local.MacroDao
import com.example.data.model.ExecutionLogEntry
import com.example.data.model.MacroProfile
import com.example.data.model.StarterTemplates
import kotlinx.coroutines.flow.Flow

class MacroRepository(private val dao: MacroDao) {
  val profiles: Flow<List<MacroProfile>> = dao.observeProfiles()
  val recentLogs: Flow<List<ExecutionLogEntry>> = dao.observeRecentLogs()

  suspend fun ensureStarterTemplatesSeeded(alreadySeeded: Boolean, markSeeded: suspend () -> Unit) {
    if (!alreadySeeded && dao.countProfiles() == 0) {
      dao.insertProfiles(StarterTemplates.buildDefaults())
      markSeeded()
      dao.insertLog(
        ExecutionLogEntry(
          profileId = null,
          profileName = "System",
          eventType = "SEEDED",
          detail = "4 editable starter templates initialized locally",
        )
      )
    }
  }

  suspend fun restoreStarterTemplates() {
    dao.insertProfiles(StarterTemplates.buildDefaults())
    logEvent(null, "Templates", "RESTORED", "Starter macro templates restored")
  }

  suspend fun resetAllProfiles(restoreTemplates: Boolean) {
    dao.deleteAllProfiles()
    dao.clearLogs()
    if (restoreTemplates) {
      dao.insertProfiles(StarterTemplates.buildDefaults())
      logEvent(null, "System", "RESET", "Profiles reset to default starter templates")
    }
  }

  suspend fun saveProfile(profile: MacroProfile): Long {
    val now = System.currentTimeMillis()
    return if (profile.id == 0L) {
      val id = dao.insertProfile(profile.copy(createdAt = now, updatedAt = now))
      logEvent(id, profile.name, "CREATED", "Delay ${profile.actionDelayMs}ms · x${profile.repeatCount}")
      id
    } else {
      dao.updateProfile(profile.copy(updatedAt = now))
      logEvent(profile.id, profile.name, "UPDATED", "Delay ${profile.actionDelayMs}ms · x${profile.repeatCount}")
      profile.id
    }
  }

  suspend fun toggleProfileEnabled(profile: MacroProfile, enabled: Boolean) {
    dao.setProfileEnabled(profile.id, enabled, System.currentTimeMillis())
    logEvent(
      profile.id,
      profile.name,
      if (enabled) "ENABLED" else "DISABLED",
      if (enabled) "Ready for manual start" else "Removed from active queue",
    )
  }

  suspend fun duplicateProfile(profile: MacroProfile): Long {
    val now = System.currentTimeMillis()
    val copy =
      profile.copy(
        id = 0L,
        name = "${profile.name} (Copy)",
        isEnabled = false,
        isStarterTemplate = false,
        createdAt = now,
        updatedAt = now,
      )
    val id = dao.insertProfile(copy)
    logEvent(id, copy.name, "CREATED", "Duplicated from ${profile.name}")
    return id
  }

  suspend fun deleteProfile(profile: MacroProfile) {
    dao.deleteProfileById(profile.id)
    logEvent(profile.id, profile.name, "DELETED", "Profile removed by user")
  }

  suspend fun restoreDeletedProfile(profile: MacroProfile): Long =
    dao.insertProfile(profile.copy(updatedAt = System.currentTimeMillis()))

  suspend fun logEvent(profileId: Long?, profileName: String, eventType: String, detail: String) {
    dao.insertLog(
      ExecutionLogEntry(
        profileId = profileId,
        profileName = profileName,
        eventType = eventType,
        detail = detail,
      )
    )
  }
}
