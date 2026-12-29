package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

@Keep
@IgnoreExtraProperties
data class BattleRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostCharacterId: String = "",
    val hostHp: Long = 1000L,
    val hostAction: String = "",
    val guestId: String = "",
    val guestName: String = "",
    val guestCharacterId: String = "",
    val guestHp: Long = 1000L,
    val guestAction: String = "",
    val memberUids: List<String> = emptyList(),
    val status: String = "waiting",
    val winnerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class OnlineBattleRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to use online multiplayer.")
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    fun observeRoom(roomCode: String): Flow<BattleRoom?> = flow {
        val uid = requireUserId()
        val normalized = roomCode.trim().uppercase()
        require(normalized.matches(Regex("^[A-Z0-9]{6}$"))) { "Invalid room code format" }
        val docPath = "battle_rooms/$normalized"
        emitAll(
            db.collection("battle_rooms").document(normalized)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(BattleRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, docPath)
                    }
                    throw error
                }
        )
    }

    fun observeMyRooms(): Flow<List<BattleRoom>> = flow {
        val uid = requireUserId()
        val path = "battle_rooms"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BattleRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(characterId: String, playerName: String): Result<String> {
        val roomCode = generateRoomCode()
        val docPath = "battle_rooms/$roomCode"
        return try {
            val uid = requireUserId()
            val safeName = playerName.trim().ifEmpty { "Fighter" }.take(40)
            val safeChar = characterId.trim().ifEmpty { com.example.data.model.STARTER_CHARACTER_ID }.take(40)
            val payload = mapOf(
                "roomCode" to roomCode,
                "hostId" to uid,
                "hostName" to safeName,
                "hostCharacterId" to safeChar,
                "hostHp" to 1000L,
                "hostAction" to "ready",
                "guestId" to "",
                "guestName" to "",
                "guestCharacterId" to "",
                "guestHp" to 1000L,
                "guestAction" to "",
                "memberUids" to listOf(uid),
                "status" to "waiting",
                "winnerId" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).set(payload).await()
            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(rawCode: String, characterId: String, playerName: String): Result<String> {
        val roomCode = rawCode.trim().uppercase()
        val docPath = "battle_rooms/$roomCode"
        return try {
            require(roomCode.matches(Regex("^[A-Z0-9]{6}$"))) { "Room code must be 6 letters or numbers" }
            val uid = requireUserId()
            val docRef = db.document(docPath)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                return Result.failure(IllegalArgumentException("Room not found: $roomCode"))
            }
            val room = snapshot.toObject(BattleRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read room data"))

            // Allow re-entering own active room gracefully
            if (uid in room.memberUids) {
                return Result.success(roomCode)
            }
            if (room.status != "waiting" || room.guestId.isNotEmpty()) {
                return Result.failure(IllegalStateException("Room is already full or finished"))
            }
            if (room.hostId == uid) {
                return Result.success(roomCode)
            }

            val safeName = playerName.trim().ifEmpty { "Rival" }.take(40)
            val safeChar = characterId.trim().ifEmpty { "najma_bolt" }.take(40)
            val updates = mapOf(
                "guestId" to uid,
                "guestName" to safeName,
                "guestCharacterId" to safeChar,
                "guestHp" to 1000L,
                "guestAction" to "ready",
                "memberUids" to listOf(room.hostId, uid),
                "status" to "active",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun performAttack(room: BattleRoom, actionLabel: String, damage: Int): Result<Unit> {
        val docPath = "battle_rooms/${room.roomCode}"
        return try {
            val uid = requireUserId()
            if (room.status != "active") return Result.success(Unit)
            val safeAction = actionLabel.trim().take(40).ifEmpty { "strike" }
            val isHost = uid == room.hostId
            val updates = if (isHost) {
                val nextHp = (room.guestHp - damage.coerceIn(10, 400)).coerceAtLeast(0L)
                val finished = nextHp == 0L
                mapOf(
                    "guestHp" to nextHp,
                    "hostAction" to safeAction,
                    "status" to if (finished) "finished" else "active",
                    "winnerId" to if (finished) uid else "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else if (uid == room.guestId) {
                val nextHp = (room.hostHp - damage.coerceIn(10, 400)).coerceAtLeast(0L)
                val finished = nextHp == 0L
                mapOf(
                    "hostHp" to nextHp,
                    "guestAction" to safeAction,
                    "status" to if (finished) "finished" else "active",
                    "winnerId" to if (finished) uid else "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                return Result.failure(IllegalStateException("Not a participant in this room"))
            }
            db.document(docPath).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRoom(roomCode: String): Result<Unit> {
        val docPath = "battle_rooms/${roomCode.trim().uppercase()}"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
