package com.example.data.remote.firebase

import android.content.Context
import android.util.Log
import com.example.data.model.FusedCapsule
import com.example.data.model.zk.ZkProofRecord
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Basic Firestore database instance service to support app state persistence.
 * Handles graceful initialization with or without pre-configured google-services.json,
 * and manages persistence of application preferences, fused capsules, and state records.
 */
class FirestoreService(private val context: Context) {

    companion object {
        private const val TAG = "FirestoreService"
        private const val COLLECTION_APP_STATE = "app_state"
        private const val COLLECTION_FUSED_CAPSULES = "fused_capsules"
        private const val COLLECTION_ZK_PROOFS = "zk_proofs"
        private const val DOC_CURRENT_STATE = "current_session_state"

        @Volatile
        private var INSTANCE: FirestoreService? = null

        fun getInstance(context: Context): FirestoreService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FirestoreService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    /**
     * Initialized FirebaseFirestore database instance.
     */
    val db: FirebaseFirestore? by lazy {
        try {
            ensureFirebaseAppInitialized(context)
            val instance = FirebaseFirestore.getInstance()
            Log.i(TAG, "FirebaseFirestore instance successfully initialized.")
            instance
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing FirebaseFirestore instance", e)
            null
        }
    }

    private fun ensureFirebaseAppInitialized(ctx: Context) {
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            try {
                // Initialize default FirebaseApp with fallback options if google-services.json is not present
                val options = FirebaseOptions.Builder()
                    .setApplicationId(ctx.packageName)
                    .setProjectId("stacknscale-ai-studios")
                    .setApiKey("AIzaSyStacknScaleFirebaseFallbackKey")
                    .build()
                FirebaseApp.initializeApp(ctx, options)
                Log.d(TAG, "FirebaseApp initialized with fallback configuration.")
            } catch (e: Exception) {
                Log.w(TAG, "Automatic FirebaseApp fallback initialization skipped or already handled: ${e.message}")
            }
        }
    }

    /**
     * Persists primary app state (current tab, network, wallet, timestamp) to Firestore.
     */
    suspend fun persistAppState(
        tabName: String,
        network: String,
        walletBalance: String,
        extraParams: Map<String, Any> = emptyMap()
    ) {
        val firestore = db ?: return
        try {
            val stateMap = mutableMapOf<String, Any>(
                "currentTab" to tabName,
                "currentNetwork" to network,
                "walletBalance" to walletBalance,
                "lastUpdatedTimestamp" to System.currentTimeMillis()
            )
            stateMap.putAll(extraParams)

            firestore.collection(COLLECTION_APP_STATE)
                .document(DOC_CURRENT_STATE)
                .set(stateMap, SetOptions.merge())
                .await()

            Log.d(TAG, "App state successfully persisted to Firestore: tab=$tabName, network=$network")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist app state to Firestore: ${e.message}")
        }
    }

    /**
     * Loads the last persisted app state from Firestore.
     */
    suspend fun loadAppState(): Map<String, Any>? {
        val firestore = db ?: return null
        return try {
            val snapshot = firestore.collection(COLLECTION_APP_STATE)
                .document(DOC_CURRENT_STATE)
                .get()
                .await()
            if (snapshot.exists()) {
                snapshot.data
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load app state from Firestore: ${e.message}")
            null
        }
    }

    /**
     * Persists a FusedCapsule to Firestore.
     */
    suspend fun persistFusedCapsule(capsule: FusedCapsule) {
        val firestore = db ?: return
        try {
            val capsuleMap = mapOf(
                "id" to capsule.id,
                "title" to capsule.title,
                "repoId" to capsule.repoId,
                "repoName" to capsule.repoName,
                "assetId" to capsule.assetId,
                "assetName" to capsule.assetName,
                "totem" to capsule.totem,
                "fusionHash" to capsule.fusionHash,
                "chain" to capsule.chain,
                "smartContractSnippet" to capsule.smartContractSnippet,
                "shaderConfig" to capsule.shaderConfig,
                "gasEstimateGwei" to capsule.gasEstimateGwei,
                "isStarred" to capsule.isStarred,
                "timestamp" to System.currentTimeMillis()
            )

            firestore.collection(COLLECTION_FUSED_CAPSULES)
                .document(capsule.id)
                .set(capsuleMap, SetOptions.merge())
                .await()

            Log.d(TAG, "Fused capsule ${capsule.id} persisted to Firestore.")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist fused capsule to Firestore: ${e.message}")
        }
    }

    /**
     * Deletes a FusedCapsule from Firestore.
     */
    suspend fun deleteFusedCapsule(capsuleId: String) {
        val firestore = db ?: return
        try {
            firestore.collection(COLLECTION_FUSED_CAPSULES)
                .document(capsuleId)
                .delete()
                .await()
            Log.d(TAG, "Fused capsule $capsuleId deleted from Firestore.")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to delete fused capsule from Firestore: ${e.message}")
        }
    }

    /**
     * Persists a ZkProofRecord to Firestore for on-chain audit and compliance.
     */
    suspend fun persistZkProofRecord(record: ZkProofRecord) {
        val firestore = db ?: return
        try {
            val recordMap = mapOf(
                "id" to record.id,
                "circuitName" to record.circuitName,
                "proofType" to record.proofType.name,
                "proofHash" to record.proofHash,
                "nullifierHash" to record.nullifierHash,
                "verificationKeyHash" to record.verificationKeyHash,
                "timestamp" to record.timestamp,
                "isVerified" to record.isVerified,
                "constraintsCount" to record.constraintsCount,
                "provingTimeMs" to record.provingTimeMs,
                "curve" to record.curve,
                "publicInputs" to record.publicInputs,
                "gasSavingsPercentage" to record.gasSavingsPercentage,
                "onChainCalldata" to (record.onChainCalldata ?: "")
            )

            firestore.collection(COLLECTION_ZK_PROOFS)
                .document(record.id)
                .set(recordMap, SetOptions.merge())
                .await()

            Log.d(TAG, "ZK Proof record ${record.id} persisted to Firestore.")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist ZK Proof record to Firestore: ${e.message}")
        }
    }

    /**
     * Google Play User Data Policy: Deletes all user session state, synced capsules,
     * and ZK proof audit logs stored in Cloud Firestore.
     */
    suspend fun deleteUserAccountAndState(): Boolean {
        val firestore = db ?: return true
        return try {
            // Delete session state document
            firestore.collection(COLLECTION_APP_STATE)
                .document(DOC_CURRENT_STATE)
                .delete()
                .await()

            // Delete synced fused capsules
            val capsuleSnapshots = firestore.collection(COLLECTION_FUSED_CAPSULES).get().await()
            if (!capsuleSnapshots.isEmpty) {
                val batch = firestore.batch()
                capsuleSnapshots.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            // Delete synced ZK proof records
            val zkSnapshots = firestore.collection(COLLECTION_ZK_PROOFS).get().await()
            if (!zkSnapshots.isEmpty) {
                val batch = firestore.batch()
                zkSnapshots.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            Log.i(TAG, "All cloud Firestore app state and user records deleted.")
            true
        } catch (e: Exception) {
            Log.w(TAG, "Cloud Firestore purge encountered offline/config condition: ${e.message}")
            false
        }
    }
}
