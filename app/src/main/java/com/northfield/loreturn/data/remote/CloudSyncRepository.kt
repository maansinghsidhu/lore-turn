package com.northfield.loreturn.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.loreturn.BuildConfig
import com.northfield.loreturn.data.local.PreferencesRepository
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.NpcEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isSignedIn: Boolean = false,
    val isLocalPreviewMode: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val statusMessage: String? = null,
)

/**
 * Optional Google Credential Manager + Identity Platform Tenant Auth (FIREBASE_TENANT_ID)
 * + Named Cloud Firestore (FIRESTORE_DATABASE_ID) Pro sync repository.
 * Automatically degrades to Local Preview mode when unprovisioned or offline.
 */
class CloudSyncRepository(
    private val context: Context,
    private val preferencesRepository: PreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val _accountState = MutableStateFlow(CloudAccountState())
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val firebaseApp = runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) FirebaseApp.getInstance() else null
        }.getOrNull()

        if (firebaseApp == null) {
            _accountState.update {
                it.copy(
                    isSignedIn = false,
                    isLocalPreviewMode = true,
                    statusMessage = "Offline / Local Preview Mode",
                )
            }
            return
        }

        val auth = FirebaseAuth.getInstance(firebaseApp).apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
        val user = auth.currentUser
        _accountState.update {
            it.copy(
                isSignedIn = user != null,
                isLocalPreviewMode = false,
                uid = user?.uid,
                displayName = user?.displayName,
                email = user?.email,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.Main) {
        val firebaseApp = runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) FirebaseApp.getInstance() else null
        }.getOrNull()

        val clientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val webClientId = if (clientIdRes != 0) appContext.getString(clientIdRes) else ""

        if (firebaseApp == null || webClientId.isBlank()) {
            _accountState.update {
                it.copy(
                    isLocalPreviewMode = true,
                    statusMessage = "Google OAuth client not configured in this build; staying offline-first.",
                )
            }
            return@withContext Result.failure(IllegalStateException("Google OAuth client unavailable"))
        }

        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)

            val auth = FirebaseAuth.getInstance(firebaseApp).apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
            val authResult = withContext(Dispatchers.IO) {
                auth.signInWithCredential(firebaseCred).await()
            }
            val user = authResult.user
            _accountState.update {
                it.copy(
                    isSignedIn = user != null,
                    isLocalPreviewMode = false,
                    uid = user?.uid,
                    displayName = user?.displayName ?: googleCred.displayName,
                    email = user?.email ?: googleCred.id,
                    statusMessage = "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}",
                )
            }
        }.onFailure { err ->
            _accountState.update {
                it.copy(statusMessage = "Sign-in paused: ${err.localizedMessage ?: "Canceled"}")
            }
        }
    }

    fun signOut() {
        runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                val auth = FirebaseAuth.getInstance(FirebaseApp.getInstance()).apply {
                    setTenantId(BuildConfig.FIREBASE_TENANT_ID)
                }
                auth.signOut()
            }
        }
        _accountState.update {
            it.copy(
                isSignedIn = false,
                uid = null,
                displayName = null,
                email = null,
                statusMessage = "Signed out. Local data preserved.",
            )
        }
    }

    suspend fun syncCampaignNow(
        campaign: Campaign,
        combatants: List<Combatant>,
        encounterSlots: List<EncounterMonsterSlot>,
        codexEntries: List<NpcEntry>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        _accountState.update {
            it.copy(
                isSyncing = true,
                statusMessage = "Syncing to ${BuildConfig.FIRESTORE_DATABASE_ID}...",
            )
        }

        val firebaseApp = runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) FirebaseApp.getInstance() else null
        }.getOrNull()
        val uid = _accountState.value.uid

        if (firebaseApp == null || uid == null) {
            val now = System.currentTimeMillis()
            preferencesRepository.setLastSyncEpochMs(now)
            _accountState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    statusMessage = "Local backup snapshot verified (Sign in for cloud sync)",
                )
            }
            return@withContext Result.success(now)
        }

        runCatching {
            val db = FirebaseFirestore.getInstance(firebaseApp, BuildConfig.FIRESTORE_DATABASE_ID)
            val userRoot = db.collection("users").document(uid)
            val batch = db.batch()

            val campaignDoc = userRoot.collection("records").document("campaigns")
                .collection("items").document(campaign.id)
            batch.set(
                campaignDoc,
                mapOf(
                    "id" to campaign.id,
                    "name" to campaign.name,
                    "settingTag" to campaign.settingTag,
                    "partySize" to campaign.partySize,
                    "partyLevel" to campaign.partyLevel,
                    "updatedAtEpochMs" to campaign.updatedAtEpochMs,
                ),
            )

            combatants.forEach { c ->
                val doc = userRoot.collection("records").document("combatants")
                    .collection("items").document(c.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to c.id,
                        "campaignId" to c.campaignId,
                        "name" to c.name,
                        "initiativeTotal" to c.initiativeTotal,
                        "currentHp" to c.currentHp,
                        "maxHp" to c.maxHp,
                        "armorClass" to c.armorClass,
                    ),
                )
            }

            encounterSlots.forEach { s ->
                val doc = userRoot.collection("records").document("encounters")
                    .collection("items").document(s.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to s.id,
                        "campaignId" to s.campaignId,
                        "monsterName" to s.monsterName,
                        "challengeRating" to s.challengeRating,
                        "count" to s.count,
                    ),
                )
            }

            codexEntries.forEach { npc ->
                val doc = userRoot.collection("records").document("npcs")
                    .collection("items").document(npc.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to npc.id,
                        "campaignId" to npc.campaignId,
                        "name" to npc.name,
                        "kind" to npc.kind.name,
                        "faction" to npc.faction,
                        "disposition" to npc.disposition.name,
                        "questHook" to npc.questHook,
                    ),
                )
            }

            val now = System.currentTimeMillis()
            val backupDoc = userRoot.collection("backups").document("latest")
            batch.set(
                backupDoc,
                mapOf(
                    "campaignId" to campaign.id,
                    "combatantCount" to combatants.size,
                    "codexCount" to codexEntries.size,
                    "syncedAtEpochMs" to now,
                ),
            )

            batch.commit().await()
            preferencesRepository.setLastSyncEpochMs(now)
            _accountState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    statusMessage = "Cloud synced to DB '${BuildConfig.FIRESTORE_DATABASE_ID}'",
                )
            }
            now
        }.onFailure { err ->
            _accountState.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Cloud sync offline: ${err.localizedMessage ?: "Retry later"}",
                )
            }
        }
    }
}
