package com.northfield.loreturn

import android.app.Application
import com.northfield.loreturn.data.billing.PlayBillingManager
import com.northfield.loreturn.data.local.LoreDatabase
import com.northfield.loreturn.data.local.PreferencesRepository
import com.northfield.loreturn.data.local.VoiceNoteRecorder
import com.northfield.loreturn.data.remote.CloudSyncRepository
import com.northfield.loreturn.data.remote.FirebaseAiScribeRepository

class LoreTurnApplication : Application() {

    val database: LoreDatabase by lazy { LoreDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val billingManager: PlayBillingManager by lazy { PlayBillingManager(this, preferencesRepository) }
    val aiScribeRepository: FirebaseAiScribeRepository by lazy { FirebaseAiScribeRepository(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, preferencesRepository)
    }
    val voiceNoteRecorder: VoiceNoteRecorder by lazy { VoiceNoteRecorder(this) }
}
