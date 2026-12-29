package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CharacterEntity
import com.example.data.model.MissionEntity
import com.example.data.model.PlayerStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM characters ORDER BY sortOrder ASC")
    fun observeCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters")
    suspend fun getCharactersOnce(): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getCharacterById(id: String): CharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterEntity>)

    @Update
    suspend fun updateCharacter(character: CharacterEntity)

    @Query("UPDATE characters SET isUnlocked = 1")
    suspend fun unlockAllCharacters()

    @Query(
        "UPDATE characters SET attack = 100, speed = 100, energy = 100, " +
            "defense = 100, domainPower = 100, envControl = 100"
    )
    suspend fun maxAllCharacterStats()

    @Query("UPDATE characters SET isUnlocked = 1 WHERE id = :characterId")
    suspend fun unlockCharacter(characterId: String)

    @Query("SELECT * FROM missions ORDER BY chapter ASC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Query("SELECT * FROM missions WHERE id = :id LIMIT 1")
    suspend fun getMissionById(id: String): MissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<MissionEntity>)

    @Query("UPDATE missions SET isCompleted = 1 WHERE id = :missionId")
    suspend fun markMissionCompleted(missionId: String)

    @Query("SELECT * FROM player_state WHERE id = 1 LIMIT 1")
    fun observePlayerState(): Flow<PlayerStateEntity?>

    @Query("SELECT * FROM player_state WHERE id = 1 LIMIT 1")
    suspend fun getPlayerStateOnce(): PlayerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerState(state: PlayerStateEntity)
}
