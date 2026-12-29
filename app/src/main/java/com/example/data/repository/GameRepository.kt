package com.example.data.repository

import com.example.data.local.GameDao
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.CharacterEntity
import com.example.data.model.DistrictId
import com.example.data.model.GameCatalog
import com.example.data.model.MAX_ENERGY_SHARDS
import com.example.data.model.MAX_GOLD_BALANCE
import com.example.data.model.MAX_STAT_VALUE
import com.example.data.model.MissionEntity
import com.example.data.model.PlayerStateEntity
import com.example.data.model.TechniqueCategory
import com.example.data.model.TimeOfDay
import com.example.data.model.WeatherMode
import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {
    val characters: Flow<List<CharacterEntity>> = dao.observeCharacters()
    val missions: Flow<List<MissionEntity>> = dao.observeMissions()
    val playerState: Flow<PlayerStateEntity?> = dao.observePlayerState()

    suspend fun ensureSeeded() {
        val existingChars = dao.getCharactersOnce()
        val existingArhman = existingChars.firstOrNull { it.id == ARHMAN_CHARACTER_ID }
        val existingGoku = existingChars.firstOrNull { it.id == com.example.data.model.STARTER_CHARACTER_ID }
        val existingKaido = existingChars.firstOrNull { it.id == "kaido_beast" }
        val existingBoros = existingChars.firstOrNull { it.id == "lord_boros" }
        val needsCatalogRefresh = existingChars.isEmpty() ||
            existingArhman?.nameAr != "عبدالرحمن قاسم" ||
            existingGoku == null ||
            existingKaido == null ||
            existingBoros == null

        if (needsCatalogRefresh) {
            val stateBefore = dao.getPlayerStateOnce()
            val seeded = GameCatalog.seedCharacters().map { ch ->
                if (stateBefore?.directorModeEnabled == true) {
                    ch.copy(isUnlocked = true, attack = 100, speed = 100, energy = 100, defense = 100, domainPower = 100, envControl = 100)
                } else {
                    ch
                }
            }
            dao.insertCharacters(seeded)
            dao.insertMissions(GameCatalog.seedMissions())
            val nextState = (stateBefore ?: PlayerStateEntity()).let { s ->
                if (seeded.none { it.id == s.activeCharacterId }) {
                    s.copy(activeCharacterId = com.example.data.model.STARTER_CHARACTER_ID)
                } else {
                    s
                }
            }
            dao.savePlayerState(nextState)
        } else {
            if (dao.getMissionsOnce().isEmpty()) {
                dao.insertMissions(GameCatalog.seedMissions())
            }
            if (dao.getPlayerStateOnce() == null) {
                dao.savePlayerState(PlayerStateEntity())
            }
        }
    }

    suspend fun setActiveCharacter(characterId: String) {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        val character = dao.getCharacterById(characterId) ?: return
        if (!character.isUnlocked && !state.directorModeEnabled) return
        dao.savePlayerState(state.copy(activeCharacterId = characterId))
    }

    suspend fun setActiveDistrict(districtId: DistrictId) {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        dao.savePlayerState(state.copy(activeDistrictId = districtId.id))
    }

    suspend fun activateDirectorMode() {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        dao.unlockAllCharacters()
        dao.maxAllCharacterStats()
        dao.savePlayerState(
            state.copy(
                directorModeUnlocked = true,
                directorModeEnabled = true,
                goldBalance = MAX_GOLD_BALANCE,
                energyShards = MAX_ENERGY_SHARDS,
                infiniteEnergy = true,
                activeCharacterId = ARHMAN_CHARACTER_ID
            )
        )
    }

    suspend fun toggleDirectorMode(enabled: Boolean) {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        if (!state.directorModeUnlocked && enabled) {
            activateDirectorMode()
            return
        }
        if (enabled) {
            dao.unlockAllCharacters()
            dao.savePlayerState(
                state.copy(
                    directorModeEnabled = true,
                    goldBalance = MAX_GOLD_BALANCE,
                    energyShards = MAX_ENERGY_SHARDS,
                    infiniteEnergy = true
                )
            )
        } else {
            dao.savePlayerState(
                state.copy(
                    directorModeEnabled = false,
                    infiniteEnergy = false
                )
            )
        }
    }

    suspend fun upgradeCharacterStat(characterId: String, statKey: String, amount: Int = 5): Boolean {
        val character = dao.getCharacterById(characterId) ?: return false
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        val cost = if (state.directorModeEnabled) 0L else 1_500L
        if (!state.directorModeEnabled && state.goldBalance < cost) return false

        val updated = when (statKey) {
            "attack" -> character.copy(attack = (character.attack + amount).coerceAtMost(MAX_STAT_VALUE))
            "speed" -> character.copy(speed = (character.speed + amount).coerceAtMost(MAX_STAT_VALUE))
            "energy" -> character.copy(energy = (character.energy + amount).coerceAtMost(MAX_STAT_VALUE))
            "defense" -> character.copy(defense = (character.defense + amount).coerceAtMost(MAX_STAT_VALUE))
            "domainPower" -> character.copy(domainPower = (character.domainPower + amount).coerceAtMost(MAX_STAT_VALUE))
            "envControl" -> character.copy(envControl = (character.envControl + amount).coerceAtMost(MAX_STAT_VALUE))
            else -> return false
        }
        if (updated == character) return false
        dao.updateCharacter(updated)
        if (cost > 0L) {
            dao.savePlayerState(state.copy(goldBalance = (state.goldBalance - cost).coerceAtLeast(0L)))
        }
        return true
    }

    suspend fun maxCharacterStats(characterId: String) {
        val character = dao.getCharacterById(characterId) ?: return
        dao.updateCharacter(
            character.copy(
                attack = MAX_STAT_VALUE,
                speed = MAX_STAT_VALUE,
                energy = MAX_STAT_VALUE,
                defense = MAX_STAT_VALUE,
                domainPower = MAX_STAT_VALUE,
                envControl = MAX_STAT_VALUE
            )
        )
    }

    suspend fun updateAuraColor(characterId: String, auraColorId: String) {
        val character = dao.getCharacterById(characterId) ?: return
        dao.updateCharacter(character.copy(auraColorId = auraColorId))
    }

    suspend fun equipTechnique(characterId: String, category: TechniqueCategory, techniqueId: String) {
        val character = dao.getCharacterById(characterId) ?: return
        val updated = when (category) {
            TechniqueCategory.STRIKE -> character.copy(slot1TechId = techniqueId)
            TechniqueCategory.BURST -> character.copy(slot2TechId = techniqueId)
            TechniqueCategory.MOBILITY -> character.copy(slot3TechId = techniqueId)
            TechniqueCategory.ULTIMATE -> character.copy(slot4TechId = techniqueId)
        }
        dao.updateCharacter(updated)
    }

    suspend fun completeMissionAndRescue(missionId: String): CharacterEntity? {
        val mission = dao.getMissionById(missionId) ?: return null
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        val newlyRescued = dao.getCharacterById(mission.rescueCharacterId)

        dao.markMissionCompleted(missionId)
        dao.unlockCharacter(mission.rescueCharacterId)

        val newGold = (state.goldBalance + mission.rewardGold).coerceAtMost(MAX_GOLD_BALANCE)
        val newShards = (state.energyShards + mission.rewardShards).coerceAtMost(MAX_ENERGY_SHARDS)
        dao.savePlayerState(
            state.copy(
                goldBalance = newGold,
                energyShards = newShards,
                wantedLevel = (state.wantedLevel + 1).coerceAtMost(5)
            )
        )
        return newlyRescued?.copy(isUnlocked = true)
    }

    suspend fun addEnvironmentReward(gold: Long, destroyedCount: Int) {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        val newGold = if (state.directorModeEnabled) MAX_GOLD_BALANCE
        else (state.goldBalance + gold).coerceAtMost(MAX_GOLD_BALANCE)
        dao.savePlayerState(
            state.copy(
                goldBalance = newGold,
                totalDestroyedProps = state.totalDestroyedProps + destroyedCount
            )
        )
    }

    suspend fun setEnvironmentOptions(
        weather: WeatherMode? = null,
        timeOfDay: TimeOfDay? = null,
        lowGravity: Boolean? = null,
        infiniteEnergy: Boolean? = null,
        wantedLevel: Int? = null
    ) {
        val state = dao.getPlayerStateOnce() ?: PlayerStateEntity()
        dao.savePlayerState(
            state.copy(
                weatherMode = weather?.id ?: state.weatherMode,
                timeOfDay = timeOfDay?.id ?: state.timeOfDay,
                lowGravity = lowGravity ?: state.lowGravity,
                infiniteEnergy = infiniteEnergy ?: state.infiniteEnergy,
                wantedLevel = wantedLevel?.coerceIn(0, 5) ?: state.wantedLevel
            )
        )
    }

    suspend fun resetProgress() {
        dao.insertCharacters(GameCatalog.seedCharacters())
        dao.insertMissions(GameCatalog.seedMissions())
        dao.savePlayerState(PlayerStateEntity())
    }
}
