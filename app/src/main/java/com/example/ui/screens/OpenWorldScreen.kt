package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.DistrictId
import com.example.data.model.GameCatalog
import com.example.data.model.TechniqueSpec
import com.example.data.model.TimeOfDay
import com.example.data.model.WeatherMode
import com.example.ui.components.AnimaAsyncImage
import com.example.ui.components.AuraCharacterAvatar
import com.example.ui.components.auraColorOf
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.theme.VoidViolet
import com.example.ui.viewmodel.GameUiState
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class WorldProp(
    val id: Int,
    var x: Float,
    var y: Float,
    var hp: Float,
    val maxHp: Float,
    val kind: Int, // 0 = Neon Crystal, 1 = Energy Tower, 2 = Holo Billboard
    var hitFlash: Float = 0f,
    var destroyed: Boolean = false
)

private data class ShockwaveEffect(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    val color: Color,
    var alpha: Float = 1f,
    val isDomain: Boolean = false
)

private data class EnergyParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color
)

private data class ScorchCrater(
    val x: Float,
    val y: Float,
    val radius: Float,
    val color: Color
)

private data class DamagePopup(
    val text: String,
    var x: Float,
    var y: Float,
    var life: Float,
    val color: Color
)

@Composable
fun OpenWorldScreen(
    uiState: GameUiState,
    onSelectDistrict: (DistrictId) -> Unit,
    onCompleteMission: () -> Unit,
    onPropDestroyed: () -> Unit,
    onCycleWeather: () -> Unit,
    onCycleTime: () -> Unit,
    onToggleLowGravity: () -> Unit,
    onToggleInfiniteEnergy: () -> Unit,
    onOpenDirector: () -> Unit,
    onOpenRoster: () -> Unit,
    onOpenControls: () -> Unit,
    onOpenTutorial: () -> Unit,
    onTechniqueFired: (String, String, Int) -> Unit,
    onPropShatterSfx: () -> Unit,
    onToggleSound: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val activeChar = uiState.activeCharacter ?: return
    val activeAura = auraColorOf(activeChar)
    val district = uiState.activeDistrict
    val mission = uiState.activeMission
    val isDirector = uiState.playerState.directorModeEnabled
    val isArhman = activeChar.id == ARHMAN_CHARACTER_ID

    val tech1 = remember(activeChar.slot1TechId) { GameCatalog.techniqueById(activeChar.slot1TechId) }
    val tech2 = remember(activeChar.slot2TechId) { GameCatalog.techniqueById(activeChar.slot2TechId) }
    val tech3 = remember(activeChar.slot3TechId) { GameCatalog.techniqueById(activeChar.slot3TechId) }
    val tech4 = remember(activeChar.slot4TechId) { GameCatalog.techniqueById(activeChar.slot4TechId) }

    // Normalized world space [0..1]
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.70f) }
    var playerFacingX by remember { mutableFloatStateOf(0f) }
    var playerFacingY by remember { mutableFloatStateOf(-1f) }
    var joystickX by remember { mutableFloatStateOf(0f) }
    var joystickY by remember { mutableFloatStateOf(0f) }

    var playerHp by remember(activeChar.id) { mutableFloatStateOf(100f) }
    var playerEnergy by remember { mutableFloatStateOf(100f) }
    var shakeAmount by remember { mutableFloatStateOf(0f) }
    var beamFlash by remember { mutableFloatStateOf(0f) }
    var beamColor by remember { mutableStateOf(CyberCyan) }
    var domainFlash by remember { mutableFloatStateOf(0f) }
    var speedLineFlash by remember { mutableFloatStateOf(0f) }
    var worldTime by remember { mutableFloatStateOf(0f) }
    var comboCount by remember { mutableIntStateOf(0) }
    var lastHitTime by remember { mutableFloatStateOf(-10f) }

    // Boss & Rescue Cage
    var bossX by remember(mission?.id, district.id) { mutableFloatStateOf(0.5f) }
    var bossY by remember(mission?.id, district.id) { mutableFloatStateOf(0.30f) }
    val bossMaxHp = (mission?.villainMaxHp ?: 360).toFloat()
    var bossHp by remember(mission?.id, district.id) { mutableFloatStateOf(bossMaxHp) }
    var bossHitFlash by remember { mutableFloatStateOf(0f) }
    var bossAttackTimer by remember { mutableFloatStateOf(0f) }
    var bossTriggeredRescue by remember(mission?.id) { mutableStateOf(false) }

    val cageX = 0.50f
    val cageY = 0.19f
    val props = remember(district.id) {
        mutableStateListOf(
            WorldProp(1, 0.19f, 0.42f, 90f, 90f, 0),
            WorldProp(2, 0.81f, 0.44f, 110f, 110f, 1),
            WorldProp(3, 0.24f, 0.72f, 80f, 80f, 2),
            WorldProp(4, 0.77f, 0.71f, 95f, 95f, 0),
            WorldProp(5, 0.36f, 0.52f, 70f, 70f, 2),
            WorldProp(6, 0.65f, 0.53f, 75f, 75f, 1)
        )
    }

    val shockwaves = remember { mutableStateListOf<ShockwaveEffect>() }
    val particles = remember { mutableStateListOf<EnergyParticle>() }
    val craters = remember(district.id) { mutableStateListOf<ScorchCrater>() }
    val popups = remember { mutableStateListOf<DamagePopup>() }

    var cd1 by remember { mutableFloatStateOf(0f) }
    var cd2 by remember { mutableFloatStateOf(0f) }
    var cd3 by remember { mutableFloatStateOf(0f) }
    var cd4 by remember { mutableFloatStateOf(0f) }

    var destroyedLocalCount by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val rainDrops = remember {
        List(42) {
            Triple(Random.nextFloat(), Random.nextFloat(), 0.45f + Random.nextFloat() * 0.6f)
        }
    }

    fun spawnParticles(cx: Float, cy: Float, color: Color, count: Int, speedScale: Float = 1f) {
        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = (0.08f + Random.nextFloat() * 0.24f) * speedScale
            particles.add(
                EnergyParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    life = 0.55f + Random.nextFloat() * 0.45f,
                    maxLife = 1.0f,
                    size = 3f + Random.nextFloat() * 5.5f,
                    color = color
                )
            )
        }
    }

    fun triggerTechnique(slot: Int, spec: TechniqueSpec) {
        val currentCd = when (slot) {
            1 -> cd1
            2 -> cd2
            3 -> cd3
            else -> cd4
        }
        if (currentCd > 0f) return
        val hasEnergy = isDirector || isArhman || uiState.playerState.infiniteEnergy || playerEnergy >= spec.energyCost
        if (!hasEnergy) return

        if (!isDirector && !isArhman && !uiState.playerState.infiniteEnergy) {
            playerEnergy = (playerEnergy - spec.energyCost).coerceAtLeast(0f)
        }
        val cdMult = if (isArhman) 0.35f else if (isDirector) 0.45f else 1f
        when (slot) {
            1 -> cd1 = spec.cooldownSec * cdMult
            2 -> cd2 = spec.cooldownSec * cdMult
            3 -> cd3 = spec.cooldownSec * cdMult
            else -> cd4 = spec.cooldownSec * cdMult
        }

        val techColor = Color(spec.element.colorHex)
        onTechniqueFired(activeChar.id, spec.nameAr, slot)
        haptics.performHapticFeedback(
            if (slot == 4 || slot == 2) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
        beamColor = if (isArhman) SovereignGold else techColor
        if (slot == 2 || slot == 4) beamFlash = if (slot == 4) 0.9f else 0.55f
        if (slot == 4) domainFlash = 1.0f
        if (slot == 3) speedLineFlash = 0.7f
        val statBoost = 1f + (activeChar.attack + activeChar.domainPower) / 140f
        val directorBoost = if (isArhman) 9.9f else if (isDirector) 1.75f else 1f
        val totalDamage = if (isArhman) 9999 else (spec.power * statBoost * directorBoost * 0.48f).roundToInt()

        // Mobility dash replaces cars!
        if (slot == 3) {
            val dirLen = hypot(joystickX, joystickY)
            val dx = if (dirLen > 0.1f) joystickX / dirLen else playerFacingX
            val dy = if (dirLen > 0.1f) joystickY / dirLen else playerFacingY
            repeat(8) { step ->
                val t = step / 8f
                spawnParticles(
                    cx = playerX + dx * 0.18f * t,
                    cy = playerY + dy * 0.18f * t,
                    color = techColor,
                    count = 2,
                    speedScale = 0.5f
                )
            }
            playerX = (playerX + dx * 0.21f).coerceIn(0.08f, 0.92f)
            playerY = (playerY + dy * 0.21f).coerceIn(0.16f, 0.88f)
        }

        val hitRadius = 0.18f * spec.radiusScale
        shockwaves.add(
            ShockwaveEffect(
                x = playerX,
                y = playerY,
                radius = 0.03f,
                maxRadius = hitRadius,
                color = techColor,
                isDomain = slot == 4
            )
        )
        spawnParticles(playerX, playerY, techColor, if (slot == 4) 36 else 18, if (slot == 4) 1.6f else 1.0f)
        shakeAmount = if (slot == 4) 18f else if (slot == 2) 10f else 5f

        if (slot == 2 || slot == 4) {
            craters.add(ScorchCrater(playerX, playerY, if (slot == 4) 0.11f else 0.065f, techColor))
            if (craters.size > 10) craters.removeAt(0)
        }

        // Environmental interaction: damage & shatter props
        props.forEach { prop ->
            if (!prop.destroyed && hypot(prop.x - playerX, prop.y - playerY) <= hitRadius + 0.06f) {
                prop.hp -= totalDamage * 0.85f
                prop.hitFlash = 0.25f
                if (prop.hp <= 0f) {
                    prop.destroyed = true
                    destroyedLocalCount += 1
                    spawnParticles(prop.x, prop.y, Color(0xFFFFD046), 18, 1.3f)
                    popups.add(DamagePopup("تحطيم +500", prop.x, prop.y - 0.03f, 1.1f, SovereignGold))
                    onPropShatterSfx()
                    onPropDestroyed()
                }
            }
        }

        // Hit Villain Boss
        val bossDist = hypot(bossX - playerX, bossY - playerY)
        if (bossHp > 0f && (slot == 4 || bossDist <= hitRadius + 0.09f)) {
            bossHp = (bossHp - totalDamage).coerceAtLeast(0f)
            bossHitFlash = 0.25f
            comboCount = if (worldTime - lastHitTime < 2.6f) comboCount + 1 else 1
            lastHitTime = worldTime
            popups.add(DamagePopup(if (isArhman) "-∞" else "-$totalDamage", bossX, bossY - 0.05f, 0.95f, if (isArhman) SovereignGold else techColor))
            spawnParticles(bossX, bossY, techColor, 14, 1.2f)

            if (bossHp <= 0f && !bossTriggeredRescue && mission != null) {
                bossTriggeredRescue = true
                spawnParticles(cageX, cageY, QuantumEmerald, 36, 1.8f)
                shockwaves.add(ShockwaveEffect(cageX, cageY, 0.04f, 0.34f, QuantumEmerald, isDomain = true))
                onCompleteMission()
            }
        }
    }

    // Smooth real-time game loop
    LaunchedEffect(activeChar.id, district.id, mission?.id) {
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastNanos = now
                worldTime += dt

                // Cooldowns & regen
                cd1 = (cd1 - dt).coerceAtLeast(0f)
                cd2 = (cd2 - dt).coerceAtLeast(0f)
                cd3 = (cd3 - dt).coerceAtLeast(0f)
                cd4 = (cd4 - dt).coerceAtLeast(0f)
                shakeAmount = (shakeAmount - dt * 38f).coerceAtLeast(0f)
                beamFlash = (beamFlash - dt * 1.9f).coerceAtLeast(0f)
                domainFlash = (domainFlash - dt * 1.15f).coerceAtLeast(0f)
                speedLineFlash = (speedLineFlash - dt * 2.3f).coerceAtLeast(0f)

                val energyRegen = if (isDirector || isArhman || uiState.playerState.infiniteEnergy) 100f else 11f + activeChar.energy * 0.08f
                playerEnergy = (playerEnergy + energyRegen * dt).coerceAtMost(100f)
                if (isDirector || isArhman) playerHp = 100f

                // Move player
                val speedFactor = (0.28f + (activeChar.speed / 100f) * 0.25f) * (if (uiState.playerState.lowGravity) 1.35f else 1f)
                if (hypot(joystickX, joystickY) > 0.06f) {
                    playerX = (playerX + joystickX * speedFactor * dt).coerceIn(0.08f, 0.92f)
                    playerY = (playerY + joystickY * speedFactor * dt).coerceIn(0.16f, 0.88f)
                    val len = hypot(joystickX, joystickY)
                    playerFacingX = joystickX / len
                    playerFacingY = joystickY / len
                    if (Random.nextFloat() < 0.35f) {
                        particles.add(
                            EnergyParticle(
                                x = playerX + (Random.nextFloat() - 0.5f) * 0.02f,
                                y = playerY + (Random.nextFloat() - 0.5f) * 0.02f,
                                vx = -playerFacingX * 0.05f,
                                vy = -playerFacingY * 0.05f,
                                life = 0.35f,
                                maxLife = 0.35f,
                                size = if (isArhman) 5.5f else 3.5f,
                                color = activeAura
                            )
                        )
                    }
                }

                // Boss patrol & chase
                if (bossHp > 0f) {
                    val toPx = playerX - bossX
                    val toPy = playerY - bossY
                    val d = hypot(toPx, toPy)
                    if (d > 0.14f) {
                        bossX += (toPx / d) * 0.075f * dt
                        bossY += (toPy / d) * 0.065f * dt
                    }
                    bossAttackTimer += dt
                    if (bossAttackTimer >= 3.2f) {
                        bossAttackTimer = 0f
                        shockwaves.add(ShockwaveEffect(bossX, bossY, 0.02f, 0.19f, ViceMagenta))
                        if (d < 0.22f && !isDirector && !isArhman) {
                            val dmg = (10f - activeChar.defense * 0.05f).coerceAtLeast(2f)
                            playerHp = (playerHp - dmg).coerceAtLeast(15f)
                            popups.add(DamagePopup("-${dmg.roundToInt()}", playerX, playerY - 0.04f, 0.8f, ErrorNeon))
                        }
                    }
                }
                bossHitFlash = (bossHitFlash - dt).coerceAtLeast(0f)

                // Update props flash & respawn destroyed props after 12s for open-world fun
                props.forEach { prop ->
                    prop.hitFlash = (prop.hitFlash - dt).coerceAtLeast(0f)
                }
                if (props.all { it.destroyed }) {
                    props.forEach {
                        it.destroyed = false
                        it.hp = it.maxHp
                    }
                }

                // Update shockwaves
                for (i in shockwaves.indices.reversed()) {
                    val s = shockwaves[i]
                    s.radius += (s.maxRadius * 2.8f) * dt
                    s.alpha = (1f - s.radius / s.maxRadius).coerceAtLeast(0f)
                    if (s.radius >= s.maxRadius) shockwaves.removeAt(i)
                }

                // Update particles
                for (i in particles.indices.reversed()) {
                    val p = particles[i]
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    if (!uiState.playerState.lowGravity) {
                        p.vy += 0.12f * dt
                    }
                    p.life -= dt
                    if (p.life <= 0f) particles.removeAt(i)
                }

                // Update popups
                for (i in popups.indices.reversed()) {
                    val pop = popups[i]
                    pop.y -= 0.06f * dt
                    pop.life -= dt
                    if (pop.life <= 0f) popups.removeAt(i)
                }

                frameTick += 1
            }
        }
    }

    val shakeX = if (shakeAmount > 0.2f) ((Random.nextFloat() - 0.5f) * shakeAmount).roundToInt() else 0
    val shakeY = if (shakeAmount > 0.2f) ((Random.nextFloat() - 0.5f) * shakeAmount).roundToInt() else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .offset { IntOffset(shakeX, shakeY) }
    ) {
        // Layered 3D City Key-Art backdrop softly tinted by Time of Day
        val cityTint = when (uiState.timeOfDay) {
            TimeOfDay.SUNSET -> Color(0xFF31143B).copy(alpha = 0.55f)
            TimeOfDay.NIGHT -> Color(0xFF060A1E).copy(alpha = 0.78f)
            TimeOfDay.DAWN -> Color(0xFF422714).copy(alpha = 0.45f)
        }
        AnimaAsyncImage(
            resId = R.drawable.img_anima_city_3d_1798469728379,
            contentDescription = "خلفية أنيما سيتي",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            cityTint,
                            ObsidianVoid.copy(alpha = 0.72f),
                            ObsidianVoid.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Interactive 2.5D Perspective Open-World Arena Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas smoothly redraws at 60fps
            val _tick = frameTick
            val w = size.width
            val h = size.height
            val districtColor = Color(district.accentHex)

            // Perspective neon energy grid floor
            val horizonY = h * 0.14f
            for (i in 0..10) {
                val t = i / 10f
                val y = horizonY + (h - horizonY) * (t * t)
                drawLine(
                    color = districtColor.copy(alpha = 0.10f + t * 0.14f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (i % 2 == 0) 2f else 1f
                )
            }
            for (i in -5..5) {
                val topX = w * 0.5f + i * (w * 0.05f)
                val botX = w * 0.5f + i * (w * 0.18f)
                drawLine(
                    color = districtColor.copy(alpha = 0.16f),
                    start = Offset(topX, horizonY),
                    end = Offset(botX, h),
                    strokeWidth = 1.5f
                )
            }

            // Moving highway energy ribbons (replaces cars!)
            val ribbonPhase = (worldTime * 0.25f) % 1f
            for (lane in 0..2) {
                val laneX = w * (0.34f + lane * 0.16f)
                val dashY = horizonY + ((ribbonPhase + lane * 0.33f) % 1f) * (h - horizonY)
                drawLine(
                    color = if (lane == 1) SovereignGold.copy(alpha = 0.45f) else CyberCyan.copy(alpha = 0.35f),
                    start = Offset(laneX, dashY - 36f),
                    end = Offset(laneX, dashY + 36f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }

            // Scorched ground craters from heavy techniques
            craters.forEach { crater ->
                val cx = crater.x * w
                val cy = crater.y * h
                val r = crater.radius * w
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(ObsidianVoid.copy(alpha = 0.85f), crater.color.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r
                    ),
                    topLeft = Offset(cx - r, cy - r * 0.55f),
                    size = Size(r * 2f, r * 1.1f)
                )
            }

            // Trapped Hero Rescue Cage
            drawRescueCage(
                cx = cageX * w,
                cy = cageY * h,
                time = worldTime,
                isUnlocked = bossHp <= 0f,
                accent = if (bossHp <= 0f) QuantumEmerald else CyberCyan
            )

            // Destructible Environmental Props
            props.forEach { prop ->
                if (!prop.destroyed) {
                    drawWorldProp(prop, w, h, worldTime)
                }
            }

            // Villain Boss
            if (bossHp > 0f) {
                drawVillainBoss(
                    cx = bossX * w,
                    cy = bossY * h,
                    time = worldTime,
                    hitFlash = bossHitFlash > 0f,
                    hpRatio = (bossHp / bossMaxHp).coerceIn(0f, 1f),
                    accentColor = Color(district.villainAccentHex)
                )
            }

            // Active Playable Anime Character
            drawHeroCharacter(
                cx = playerX * w,
                cy = playerY * h,
                time = worldTime,
                auraColor = activeAura,
                isArhman = isArhman,
                isDirector = isDirector
            )

            // Shockwave Rings & Domain Expansions
            shockwaves.forEach { wave ->
                val cx = wave.x * w
                val cy = wave.y * h
                val r = wave.radius * w
                if (wave.isDomain) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(wave.color.copy(alpha = wave.alpha * 0.35f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                }
                drawCircle(
                    color = wave.color.copy(alpha = wave.alpha),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = if (wave.isDomain) 8f else 5f)
                )
            }

            // Energy Particles & Debris
            particles.forEach { p ->
                val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(p.x * w, p.y * h)
                )
            }

            // Weather Effects: Neon Rain / Energy Storm
            if (uiState.weatherMode == WeatherMode.NEON_RAIN || uiState.weatherMode == WeatherMode.ENERGY_STORM) {
                rainDrops.forEach { (rx, ry, speed) ->
                    val y = ((ry + worldTime * speed) % 1f) * h
                    val x = ((rx - worldTime * 0.08f + 10f) % 1f) * w
                    drawLine(
                        color = CyberCyan.copy(alpha = 0.28f),
                        start = Offset(x, y),
                        end = Offset(x - 8f, y + 26f),
                        strokeWidth = 2f
                    )
                }
            }
            if (uiState.weatherMode == WeatherMode.ENERGY_STORM && sin(worldTime * 3.5f) > 0.94f) {
                drawRect(color = Color.White.copy(alpha = 0.14f))
                val lx = (0.2f + (sin(worldTime * 11f) * 0.3f + 0.3f)) * w
                val bolt = Path().apply {
                    moveTo(lx, 0f)
                    lineTo(lx - 20f, h * 0.22f)
                    lineTo(lx + 16f, h * 0.38f)
                    lineTo(lx - 10f, h * 0.62f)
                }
                drawPath(bolt, color = CyberCyan.copy(alpha = 0.85f), style = Stroke(width = 4f))
            }

            // Special Energy Beam (Kamehameha / Burst / Infinite Domain)
            if (beamFlash > 0f) {
                val startPt = Offset(playerX * w, playerY * h)
                val endPt = Offset(bossX * w, bossY * h)
                drawLine(
                    color = beamColor.copy(alpha = beamFlash * 0.45f),
                    start = startPt,
                    end = endPt,
                    strokeWidth = 44f * beamFlash,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = beamFlash * 0.92f),
                    start = startPt,
                    end = endPt,
                    strokeWidth = 14f * beamFlash,
                    cap = StrokeCap.Round
                )
            }

            // Dash Anime Speed Lines
            if (speedLineFlash > 0f) {
                val center = Offset(w * 0.5f, h * 0.5f)
                for (i in 0 until 14) {
                    val angle = (i / 14f) * (2f * PI.toFloat()) + worldTime * 2f
                    val inner = Offset(center.x + cos(angle) * w * 0.24f, center.y + sin(angle) * h * 0.24f)
                    val outer = Offset(center.x + cos(angle) * w * 0.65f, center.y + sin(angle) * h * 0.65f)
                    drawLine(
                        color = activeAura.copy(alpha = speedLineFlash * 0.55f),
                        start = inner,
                        end = outer,
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Domain Expansion Flash & Elemental Lightning
            if (domainFlash > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        listOf(Color.Transparent, beamColor.copy(alpha = domainFlash * 0.35f)),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = w * 0.68f
                    )
                )
                repeat(3) { idx ->
                    val bx = w * (0.22f + idx * 0.28f)
                    val boltPath = Path().apply {
                        moveTo(bx, 0f)
                        lineTo(bx + sin(worldTime * 22f + idx) * 28f, h * 0.28f)
                        lineTo(bx - cos(worldTime * 19f + idx) * 24f, h * 0.56f)
                        lineTo(bx + sin(worldTime * 17f + idx) * 18f, h * 0.85f)
                    }
                    drawPath(boltPath, color = beamColor.copy(alpha = domainFlash * 0.9f), style = Stroke(width = 4.5f))
                }
            }
        }

        // Floating Damage Popups Overlay
        popups.forEach { pop ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Text(
                    text = pop.text,
                    style = MaterialTheme.typography.titleLarge,
                    color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = (pop.x * 300).dp,
                            y = (pop.y * 560).dp
                        )
                )
            }
        }

        // Top Open-World HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // District chips + Active Hero swap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenRoster,
                    shape = RoundedCornerShape(16.dp),
                    color = GlassPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, activeAura),
                    modifier = Modifier.testTag("world_hero_switch_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AuraCharacterAvatar(character = activeChar, size = 34.dp)
                        Column {
                            Text(
                                text = activeChar.nameAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isArhman) SovereignGold else TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = if (isDirector) "مدير • 100/100" else activeChar.titleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = activeAura,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Wanted Aura Stars + Combo
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GlassPanel.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < uiState.playerState.wantedLevel) SovereignGold else DeepSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (comboCount > 1) {
                            Text(
                                text = "${comboCount}×",
                                style = MaterialTheme.typography.labelLarge,
                                color = ViceMagenta
                            )
                        } else {
                            Text(
                                text = "حطام: $destroyedLocalCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }
                }

                Surface(
                    onClick = onToggleSound,
                    shape = RoundedCornerShape(14.dp),
                    color = GlassPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (uiState.soundEnabled) SovereignGold.copy(alpha = 0.8f) else GlassBorder),
                    modifier = Modifier.testTag("world_sound_chip")
                ) {
                    Box(modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = "الأصوات والتأثيرات",
                            tint = if (uiState.soundEnabled) SovereignGold else TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Surface(
                    onClick = onOpenControls,
                    shape = RoundedCornerShape(14.dp),
                    color = GlassPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("world_controls_chip")
                ) {
                    Box(modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Gamepad, contentDescription = "تخصيص الأزرار", tint = CyberCyan, modifier = Modifier.size(19.dp))
                    }
                }

                Surface(
                    onClick = onOpenTutorial,
                    shape = RoundedCornerShape(14.dp),
                    color = GlassPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.testTag("world_tutorial_chip")
                ) {
                    Box(modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "التعليمات", tint = TextPrimary, modifier = Modifier.size(19.dp))
                    }
                }

                Surface(
                    onClick = onOpenDirector,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDirector) SovereignGold else GlassPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, SovereignGold),
                    modifier = Modifier.testTag("world_director_chip")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "وضع المدير",
                            tint = if (isDirector) ObsidianVoid else SovereignGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Player HP / Energy & Villain Boss HP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    LinearProgressIndicator(
                        progress = { (playerHp / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = QuantumEmerald,
                        trackColor = DeepSlate
                    )
                    LinearProgressIndicator(
                        progress = { (playerEnergy / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = if (isDirector || uiState.playerState.infiniteEnergy) SovereignGold else CyberCyan,
                        trackColor = DeepSlate
                    )
                }

                if (mission != null && bossHp > 0f) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${district.villainNameAr} • ${mission.objectiveAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(district.villainAccentHex),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { (bossHp / bossMaxHp).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = Color(district.villainAccentHex),
                            trackColor = DeepSlate
                        )
                    }
                }
            }

            // District Selector & Environment Sandbox Controls
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(DistrictId.entries) { d ->
                    val selected = d == district
                    Surface(
                        onClick = { onSelectDistrict(d) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color(d.accentHex).copy(alpha = 0.25f) else GlassPanel.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, if (selected) Color(d.accentHex) else GlassBorder)
                    ) {
                        Text(
                            text = d.nameAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) TextPrimary else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                item {
                    SandboxToggleChip(
                        icon = Icons.Rounded.Cloud,
                        label = uiState.weatherMode.labelAr,
                        active = uiState.weatherMode != WeatherMode.CLEAR,
                        onClick = onCycleWeather
                    )
                }
                item {
                    SandboxToggleChip(
                        icon = Icons.Rounded.WbSunny,
                        label = uiState.timeOfDay.labelAr,
                        active = true,
                        onClick = onCycleTime
                    )
                }
                item {
                    SandboxToggleChip(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "جاذبية",
                        active = uiState.playerState.lowGravity,
                        onClick = onToggleLowGravity
                    )
                }
                item {
                    SandboxToggleChip(
                        icon = Icons.Rounded.Bolt,
                        label = "طاقة ∞",
                        active = uiState.playerState.infiniteEnergy || isDirector,
                        onClick = onToggleInfiniteEnergy
                    )
                }
                if (mission != null && bossHp > 0f && isDirector) {
                    item {
                        Surface(
                            onClick = {
                                bossHp = 0f
                                bossTriggeredRescue = true
                                spawnParticles(cageX, cageY, QuantumEmerald, 40, 1.8f)
                                onCompleteMission()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = SovereignGold,
                            modifier = Modifier.testTag("director_instant_rescue_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(14.dp))
                                Text("إنقاذ فوري", style = MaterialTheme.typography.labelSmall, color = ObsidianVoid)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls: Virtual Joystick + 4 Customizable Special Anime Technique Buttons
        val btnShape = uiState.buttonStyle.shape()
        val btnScale = uiState.buttonScale
        val btnAlpha = uiState.buttonOpacity

        val joystickBlock: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .size((110f * btnScale).dp)
                    .alpha(btnAlpha)
                    .clip(CircleShape)
                    .background(GlassPanel.copy(alpha = 0.55f))
                    .border(2.dp, activeAura.copy(alpha = 0.6f), CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                joystickX = 0f
                                joystickY = 0f
                            },
                            onDragCancel = {
                                joystickX = 0f
                                joystickY = 0f
                            }
                        ) { change, _ ->
                            change.consume()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val delta = change.position - center
                            val maxR = size.width * 0.36f
                            val dist = hypot(delta.x, delta.y)
                            if (dist > 0.01f) {
                                val clamped = dist.coerceAtMost(maxR)
                                joystickX = (delta.x / dist) * (clamped / maxR)
                                joystickY = (delta.y / dist) * (clamped / maxR)
                            }
                        }
                    }
                    .testTag("open_world_joystick"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset((joystickX * 30f * btnScale).roundToInt(), (joystickY * 30f * btnScale).roundToInt()) }
                        .size((46f * btnScale).dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(activeAura, ObsidianVoid)))
                        .border(2.dp, TextPrimary.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("تحرك", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
            }
        }

        val buttonsBlock: @Composable () -> Unit = {
            Column(
                modifier = Modifier.alpha(btnAlpha),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TechniqueButton(
                        label = "المجال",
                        subLabel = tech4.nameAr.take(9),
                        icon = Icons.Rounded.AutoAwesome,
                        color = SovereignGold,
                        cooldown = cd4,
                        sizeDp = (60f * btnScale).roundToInt(),
                        shape = btnShape,
                        onClick = { triggerTechnique(4, tech4) },
                        modifier = Modifier.testTag("tech_btn_ultimate")
                    )
                    TechniqueButton(
                        label = "اندفاع",
                        subLabel = "تنقل فائق",
                        icon = Icons.Rounded.FlashOn,
                        color = CyberCyan,
                        cooldown = cd3,
                        sizeDp = (54f * btnScale).roundToInt(),
                        shape = btnShape,
                        onClick = { triggerTechnique(3, tech3) },
                        modifier = Modifier.testTag("tech_btn_dash")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TechniqueButton(
                        label = "انفجار",
                        subLabel = tech2.nameAr.take(9),
                        icon = Icons.Rounded.Whatshot,
                        color = VoidViolet,
                        cooldown = cd2,
                        sizeDp = (56f * btnScale).roundToInt(),
                        shape = btnShape,
                        onClick = { triggerTechnique(2, tech2) },
                        modifier = Modifier.testTag("tech_btn_burst")
                    )
                    TechniqueButton(
                        label = "هجوم",
                        subLabel = tech1.nameAr.take(9),
                        icon = Icons.Rounded.Shield,
                        color = ViceMagenta,
                        cooldown = cd1,
                        sizeDp = (64f * btnScale).roundToInt(),
                        shape = btnShape,
                        onClick = { triggerTechnique(1, tech1) },
                        modifier = Modifier.testTag("tech_btn_strike")
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            if (uiState.swapControls) {
                buttonsBlock()
                joystickBlock()
            } else {
                joystickBlock()
                buttonsBlock()
            }
        }
    }
}

@Composable
private fun SandboxToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) CyberCyan.copy(alpha = 0.22f) else GlassPanel.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, if (active) CyberCyan else GlassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (active) CyberCyan else TextSecondary, modifier = Modifier.size(13.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) CyberCyan else TextSecondary)
        }
    }
}

@Composable
private fun TechniqueButton(
    label: String,
    subLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    cooldown: Float,
    sizeDp: Int,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ready = cooldown <= 0f
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (ready) color.copy(alpha = 0.24f) else DeepSlate.copy(alpha = 0.85f),
        border = BorderStroke(2.dp, if (ready) color else GlassBorder),
        modifier = modifier.size(sizeDp.coerceAtLeast(48).dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = subLabel,
                tint = if (ready) color else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (ready) label else "%.1f".format(cooldown),
                style = MaterialTheme.typography.labelSmall,
                color = if (ready) TextPrimary else TextSecondary,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawHeroCharacter(
    cx: Float,
    cy: Float,
    time: Float,
    auraColor: Color,
    isArhman: Boolean,
    isDirector: Boolean
) {
    val pulse = 1f + sin(time * 5f) * 0.08f
    val haloRadius = (if (isArhman) 54f else 40f) * pulse

    // Ground glow aura
    drawOval(
        brush = Brush.radialGradient(
            listOf(auraColor.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(cx, cy + 16f),
            radius = haloRadius * 1.25f
        ),
        topLeft = Offset(cx - haloRadius * 1.2f, cy - haloRadius * 0.25f),
        size = Size(haloRadius * 2.4f, haloRadius * 0.9f)
    )

    // Floating sovereign rings for Abdulrahman Khasim (∞) or Director Mode
    if (isArhman || isDirector) {
        drawCircle(
            color = SovereignGold.copy(alpha = 0.85f),
            radius = haloRadius * 1.15f,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f)
        )
        val orbAngle = time * 2.4f
        repeat(3) { idx ->
            val a = orbAngle + idx * (2f * PI.toFloat() / 3f)
            drawCircle(
                color = if (idx == 0) SovereignGold else CyberCyan,
                radius = 7f,
                center = Offset(cx + cos(a) * haloRadius * 1.15f, cy + sin(a) * haloRadius * 0.65f)
            )
        }
    }

    // Hero stylized body silhouette
    val capePath = Path().apply {
        moveTo(cx - 16f, cy - 8f)
        lineTo(cx + 16f, cy - 8f)
        lineTo(cx + 26f + sin(time * 7f) * 6f, cy + 22f)
        lineTo(cx - 26f + sin(time * 7f) * 6f, cy + 22f)
        close()
    }
    drawPath(capePath, color = if (isArhman) Color(0xFFE5093D) else auraColor.copy(alpha = 0.85f))
    drawCircle(color = ObsidianVoid, radius = 15f, center = Offset(cx, cy - 16f))
    drawCircle(color = auraColor, radius = 15f, center = Offset(cx, cy - 16f), style = Stroke(width = 2.5f))
    drawCircle(color = TextPrimary, radius = 3.5f, center = Offset(cx - 5f, cy - 17f))
    drawCircle(color = TextPrimary, radius = 3.5f, center = Offset(cx + 5f, cy - 17f))
}

private fun DrawScope.drawVillainBoss(
    cx: Float,
    cy: Float,
    time: Float,
    hitFlash: Boolean,
    hpRatio: Float,
    accentColor: Color = ViceMagenta
) {
    val hover = sin(time * 3f) * 7f
    val y = cy + hover
    val color = if (hitFlash) Color.White else accentColor

    drawCircle(
        brush = Brush.radialGradient(
            listOf(accentColor.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(cx, y),
            radius = 74f
        ),
        radius = 74f,
        center = Offset(cx, y)
    )
    drawCircle(color = Color(0xFF140E26), radius = 26f, center = Offset(cx, y))
    drawCircle(color = color, radius = 26f, center = Offset(cx, y), style = Stroke(width = 4f))
    // Glowing villain horns
    drawLine(color, Offset(cx - 14f, y - 20f), Offset(cx - 26f, y - 42f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(color, Offset(cx + 14f, y - 20f), Offset(cx + 26f, y - 42f), strokeWidth = 5f, cap = StrokeCap.Round)
    // Menacing eyes
    drawCircle(ErrorNeon, radius = 4f, center = Offset(cx - 9f, y - 4f))
    drawCircle(ErrorNeon, radius = 4f, center = Offset(cx + 9f, y - 4f))

    // Overhead mini HP bar
    drawRoundRect(
        color = DeepSlate,
        topLeft = Offset(cx - 32f, y - 54f),
        size = Size(64f, 7f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = accentColor,
        topLeft = Offset(cx - 32f, y - 54f),
        size = Size(64f * hpRatio, 7f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

private fun DrawScope.drawRescueCage(
    cx: Float,
    cy: Float,
    time: Float,
    isUnlocked: Boolean,
    accent: Color
) {
    val pulse = 1f + sin(time * 4f) * 0.08f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, cy),
            radius = 52f * pulse
        ),
        radius = 52f * pulse,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = accent,
        radius = 28f,
        center = Offset(cx, cy),
        style = Stroke(width = 3f)
    )
    if (!isUnlocked) {
        for (i in -1..1) {
            drawLine(
                color = accent.copy(alpha = 0.85f),
                start = Offset(cx + i * 11f, cy - 26f),
                end = Offset(cx + i * 11f, cy + 26f),
                strokeWidth = 3f
            )
        }
    } else {
        drawCircle(color = QuantumEmerald, radius = 14f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawWorldProp(
    prop: WorldProp,
    w: Float,
    h: Float,
    time: Float
) {
    val cx = prop.x * w
    val cy = prop.y * h
    val color = when {
        prop.hitFlash > 0f -> Color.White
        prop.kind == 0 -> CyberCyan
        prop.kind == 1 -> SovereignGold
        else -> VoidViolet
    }
    when (prop.kind) {
        0 -> {
            // Destructible Energy Crystal
            val path = Path().apply {
                moveTo(cx, cy - 28f + sin(time * 3f + prop.id) * 4f)
                lineTo(cx + 16f, cy)
                lineTo(cx, cy + 22f)
                lineTo(cx - 16f, cy)
                close()
            }
            drawPath(path, color = color.copy(alpha = 0.4f))
            drawPath(path, color = color, style = Stroke(width = 2.5f))
        }
        1 -> {
            // Plasma Tower
            drawRoundRect(
                color = color.copy(alpha = 0.25f),
                topLeft = Offset(cx - 14f, cy - 34f),
                size = Size(28f, 48f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - 14f, cy - 34f),
                size = Size(28f, 48f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2.5f)
            )
        }
        else -> {
            // Neon Holographic Billboard
            drawRoundRect(
                color = color.copy(alpha = 0.28f),
                topLeft = Offset(cx - 24f, cy - 18f),
                size = Size(48f, 26f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - 24f, cy - 18f),
                size = Size(48f, 26f),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 2.5f)
            )
        }
    }
}
