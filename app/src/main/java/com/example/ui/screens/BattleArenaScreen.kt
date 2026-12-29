package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.CharacterEntity
import com.example.data.model.GameCatalog
import com.example.data.remote.BattleRoom
import com.example.data.remote.OnlineBattleRepository
import com.example.ui.auth.attemptSilentGoogleSignIn
import com.example.ui.auth.launchGoogleSignIn
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.AuraCharacterAvatar
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.auraColorOf
import com.example.ui.components.averagePower
import com.example.ui.i18n.tr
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private enum class ArenaMode(val labelAr: String, val labelEn: String) {
    VS_CPU("ضد الذكاء الاصطناعي", "Vs CPU"),
    LOCAL_2P("لاعبين (نفس الجهاز)", "Local 2P"),
    ONLINE_2D("أونلاين (جهازين)", "Online 2-Device")
}

@Composable
fun BattleArenaScreen(
    uiState: GameUiState,
    onBattleWonReward: (Long) -> Unit,
    onOpenTutorial: () -> Unit,
    onTechniqueFired: (String, String, Int) -> Unit,
    onToggleSound: () -> Unit
) {
    var mode by remember { mutableStateOf(ArenaMode.VS_CPU) }
    val p1Default = uiState.activeCharacter ?: uiState.characters.firstOrNull() ?: return
    val p2Default = uiState.characters.firstOrNull { it.id != p1Default.id } ?: p1Default

    var p1Id by remember(p1Default.id) { mutableStateOf(p1Default.id) }
    var p2Id by remember(p2Default.id) { mutableStateOf(p2Default.id) }

    val p1 = uiState.characters.firstOrNull { it.id == p1Id } ?: p1Default
    val p2 = uiState.characters.firstOrNull { it.id == p2Id } ?: p2Default

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("حلبة قتال الشخصيات", "Character Battle Arena"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = tr("لعب عادي • قتال ثنائي محلي • أونلاين بين جهازين", "Solo • Local 2P • Online 2-Device PvP"),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("arena_sound_button")
                ) {
                    Icon(
                        imageVector = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = tr("الأصوات", "Sound"),
                        tint = if (uiState.soundEnabled) CyberCyan else TextSecondary
                    )
                }
                IconButton(
                    onClick = onOpenTutorial,
                    modifier = Modifier.testTag("arena_tutorial_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = tr("التعليمات", "Guide"), tint = SovereignGold)
                }
            }
        }

        // Mode Switcher Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ArenaMode.entries) { m ->
                    val selected = m == mode
                    val icon = when (m) {
                        ArenaMode.VS_CPU -> Icons.Rounded.SportsMma
                        ArenaMode.LOCAL_2P -> Icons.Rounded.Group
                        ArenaMode.ONLINE_2D -> Icons.Rounded.Devices
                    }
                    Surface(
                        onClick = { mode = m },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ViceMagenta else GlassPanel,
                        border = BorderStroke(1.dp, if (selected) ViceMagenta else GlassBorder),
                        modifier = Modifier.testTag("arena_mode_${m.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) TextPrimary else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(m.labelAr, m.labelEn),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Fighter Selection Strip
        item {
            NeonGlassCard(borderColor = GlassBorder) {
                Text(
                    text = tr("اختر مقاتلك (${p1.nameAr})", "Your Fighter (${p1.nameAr})"),
                    style = MaterialTheme.typography.labelLarge,
                    color = auraColorOf(p1)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.characters, key = { "p1_${it.id}" }) { c ->
                        val unlocked = c.isUnlocked || uiState.playerState.directorModeEnabled
                        Surface(
                            onClick = { if (unlocked) p1Id = c.id },
                            shape = RoundedCornerShape(12.dp),
                            color = if (c.id == p1.id) auraColorOf(c).copy(alpha = 0.24f) else DeepSlate,
                            border = BorderStroke(1.dp, if (c.id == p1.id) auraColorOf(c) else GlassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AuraCharacterAvatar(c, size = 30.dp, locked = !unlocked)
                                Text(
                                    text = c.nameAr.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (c.id == p1.id) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }

                if (mode != ArenaMode.ONLINE_2D) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tr("اختر الخصم (${p2.nameAr})", "Opponent (${p2.nameAr})"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ViceMagenta
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.characters, key = { "p2_${it.id}" }) { c ->
                            Surface(
                                onClick = { p2Id = c.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (c.id == p2.id) ViceMagenta.copy(alpha = 0.24f) else DeepSlate,
                                border = BorderStroke(1.dp, if (c.id == p2.id) ViceMagenta else GlassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AuraCharacterAvatar(c, size = 30.dp, locked = false)
                                    Text(
                                        text = c.nameAr.split(" ").first(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (c.id == p2.id) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        when (mode) {
            ArenaMode.VS_CPU, ArenaMode.LOCAL_2P -> {
                item {
                    LocalFightArenaCard(
                        p1 = p1,
                        p2 = p2,
                        isLocal2P = mode == ArenaMode.LOCAL_2P,
                        isDirector = uiState.playerState.directorModeEnabled,
                        onTechniqueFired = onTechniqueFired,
                        onMatchWon = { onBattleWonReward(15_000L) }
                    )
                }
            }

            ArenaMode.ONLINE_2D -> {
                item {
                    OnlineMultiplayerSection(
                        selectedFighter = p1,
                        onBattleWon = { onBattleWonReward(50_000L) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalFightArenaCard(
    p1: CharacterEntity,
    p2: CharacterEntity,
    isLocal2P: Boolean,
    isDirector: Boolean,
    onTechniqueFired: (String, String, Int) -> Unit,
    onMatchWon: () -> Unit
) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var hp1 by remember(p1.id, p2.id, isLocal2P) { mutableIntStateOf(1000) }
    var hp2 by remember(p1.id, p2.id, isLocal2P) { mutableIntStateOf(1000) }
    var lastAction by remember { mutableStateOf("") }
    var clashPulse by remember { mutableFloatStateOf(0f) }
    var clashColor by remember { mutableStateOf(CyberCyan) }
    var winnerName by remember(p1.id, p2.id, isLocal2P) { mutableStateOf<String?>(null) }
    var rewarded by remember(p1.id, p2.id, isLocal2P) { mutableStateOf(false) }

    val p1Aura = auraColorOf(p1)
    val p2Aura = auraColorOf(p2)

    fun p1Attack(power: Int, label: String, color: Color) {
        if (winnerName != null) return
        val isP1Infinite = p1.id == ARHMAN_CHARACTER_ID
        val dmg = if (isP1Infinite) 1000 else (power * (1f + averagePower(p1) / 140f) * (if (isDirector) 1.4f else 1f)).toInt()
        hp2 = (hp2 - dmg).coerceAtLeast(0)
        clashColor = if (isP1Infinite) SovereignGold else color
        clashPulse = 1f
        lastAction = if (isP1Infinite) "${p1.nameAr}: $label (-∞)" else "${p1.nameAr}: $label (-$dmg)"
        if (hp2 == 0) {
            winnerName = p1.nameAr
            if (!rewarded) {
                rewarded = true
                onMatchWon()
            }
        }
    }

    fun p2Attack(power: Int, label: String, color: Color) {
        if (winnerName != null) return
        val isP1Infinite = p1.id == ARHMAN_CHARACTER_ID
        val isP2Infinite = p2.id == ARHMAN_CHARACTER_ID
        val dmg = when {
            isP1Infinite -> 0
            isP2Infinite -> 1000
            else -> (power * (1f + averagePower(p2) / 150f)).toInt()
        }
        hp1 = (hp1 - dmg).coerceAtLeast(0)
        clashColor = if (isP2Infinite) SovereignGold else color
        clashPulse = 1f
        lastAction = when {
            isP1Infinite -> "${p1.nameAr}: صدّ لانهائي! (0)"
            isP2Infinite -> "${p2.nameAr}: $label (-∞)"
            else -> "${p2.nameAr}: $label (-$dmg)"
        }
        if (hp1 == 0) {
            winnerName = p2.nameAr
        }
    }

    // CPU auto-fight AI when in VS_CPU mode
    LaunchedEffect(isLocal2P, winnerName, p1.id, p2.id) {
        if (isLocal2P || winnerName != null) return@LaunchedEffect
        while (winnerName == null) {
            delay(1800L)
            if (winnerName != null) break
            val t = GameCatalog.techniqueById(listOf(p2.slot1TechId, p2.slot2TechId, p2.slot4TechId).random())
            p2Attack((t.power * 0.72f).toInt(), t.nameAr, Color(t.element.colorHex))
        }
    }

    LaunchedEffect(clashPulse) {
        if (clashPulse > 0f) {
            delay(220L)
            clashPulse = 0f
        }
    }

    NeonGlassCard(borderColor = if (winnerName != null) SovereignGold else ViceMagenta) {
        // HP Bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${p1.nameAr} ($hp1)", style = MaterialTheme.typography.labelMedium, color = p1Aura, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (hp1 / 1000f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                    color = p1Aura,
                    trackColor = DeepSlate,
                    strokeCap = StrokeCap.Round
                )
            }
            Text("VS", style = MaterialTheme.typography.titleLarge, color = SovereignGold, fontWeight = FontWeight.ExtraBold)
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("${p2.nameAr} ($hp2)", style = MaterialTheme.typography.labelMedium, color = p2Aura, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (hp2 / 1000f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                    color = p2Aura,
                    trackColor = DeepSlate,
                    strokeCap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Clash Canvas Arena
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF140D2A), ObsidianVoid)))
                .border(1.dp, if (clashPulse > 0f) clashColor else GlassBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawLine(GlassBorder.copy(alpha = 0.45f), Offset(0f, h * 0.78f), Offset(w, h * 0.78f), 3f)
                // Fighter 1 aura sphere
                drawCircle(p1Aura.copy(alpha = 0.35f), 42f, Offset(w * 0.24f, h * 0.56f))
                drawCircle(p1Aura, 24f, Offset(w * 0.24f, h * 0.56f), style = Stroke(4f))
                // Fighter 2 aura sphere
                drawCircle(p2Aura.copy(alpha = 0.35f), 42f, Offset(w * 0.76f, h * 0.56f))
                drawCircle(p2Aura, 24f, Offset(w * 0.76f, h * 0.56f), style = Stroke(4f))
                // Multi-layered clash energy beam & impact shockwave
                if (clashPulse > 0f) {
                    drawLine(clashColor.copy(alpha = 0.45f), Offset(w * 0.24f, h * 0.56f), Offset(w * 0.76f, h * 0.56f), strokeWidth = 28f, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.9f), Offset(w * 0.24f, h * 0.56f), Offset(w * 0.76f, h * 0.56f), strokeWidth = 9f, cap = StrokeCap.Round)
                    drawCircle(clashColor.copy(alpha = 0.55f), 74f, Offset(w * 0.5f, h * 0.56f))
                    drawCircle(Color.White.copy(alpha = 0.7f), 32f, Offset(w * 0.5f, h * 0.56f))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (winnerName != null) {
                    Text(
                        text = tr("الفائز: $winnerName", "Winner: $winnerName"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SovereignGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else if (lastAction.isNotEmpty()) {
                    Text(lastAction, style = MaterialTheme.typography.labelLarge, color = clashColor)
                } else {
                    Text(tr("ابدأ الاشتباك بالتقنيات الخاصة!", "Start the clash with anime techniques!"), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Player 1 Techniques
        Text(tr("تحكم اللاعب 1 (${p1.nameAr})", "Player 1 (${p1.nameAr})"), style = MaterialTheme.typography.labelSmall, color = p1Aura)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val t1 = GameCatalog.techniqueById(p1.slot1TechId)
            val t2 = GameCatalog.techniqueById(p1.slot2TechId)
            val t4 = GameCatalog.techniqueById(p1.slot4TechId)
            FightActionButton(Modifier.weight(1f), tr("هجوم", "Strike"), Icons.Rounded.FlashOn, p1Aura) {
                onTechniqueFired(p1.id, t1.nameAr, 1)
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                p1Attack(t1.power, t1.nameAr, p1Aura)
            }
            FightActionButton(Modifier.weight(1f), tr("انفجار", "Burst"), Icons.Rounded.Whatshot, VoidViolet) {
                onTechniqueFired(p1.id, t2.nameAr, 2)
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                p1Attack(t2.power, t2.nameAr, VoidViolet)
            }
            FightActionButton(Modifier.weight(1f), tr("المجال", "Domain"), Icons.Rounded.AutoAwesome, SovereignGold) {
                onTechniqueFired(p1.id, t4.nameAr, 4)
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                p1Attack(t4.power, t4.nameAr, SovereignGold)
            }
        }

        // Player 2 Controls when Local 2-Player Same Screen is selected
        if (isLocal2P) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(tr("تحكم اللاعب 2 (${p2.nameAr}) — نفس الجهاز", "Player 2 (${p2.nameAr}) — Same Device"), style = MaterialTheme.typography.labelSmall, color = p2Aura)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val r1 = GameCatalog.techniqueById(p2.slot1TechId)
                val r2 = GameCatalog.techniqueById(p2.slot2TechId)
                val r4 = GameCatalog.techniqueById(p2.slot4TechId)
                FightActionButton(Modifier.weight(1f), tr("هجوم", "Strike"), Icons.Rounded.Bolt, p2Aura) {
                    p2Attack(r1.power, r1.nameAr, p2Aura)
                }
                FightActionButton(Modifier.weight(1f), tr("انفجار", "Burst"), Icons.Rounded.Whatshot, ViceMagenta) {
                    p2Attack(r2.power, r2.nameAr, ViceMagenta)
                }
                FightActionButton(Modifier.weight(1f), tr("المجال", "Domain"), Icons.Rounded.AutoAwesome, CyberCyan) {
                    p2Attack(r4.power, r4.nameAr, CyberCyan)
                }
            }
        }

        if (winnerName != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    hp1 = 1000
                    hp2 = 1000
                    winnerName = null
                    rewarded = false
                    lastAction = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("إعادة النزال", "Rematch"), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun FightActionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.22f),
        border = BorderStroke(1.2.dp, color),
        modifier = modifier.height(50.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun OnlineMultiplayerSection(
    selectedFighter: CharacterEntity,
    onBattleWon: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val repository = remember { OnlineBattleRepository(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptSilentGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onSignedIn = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {}
            )
        }
    }

    if (currentUser == null) {
        NeonGlassCard(borderColor = CyberCyan) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("القتال المباشر عبر الإنترنت بين جهازين", "Real-Time Online 2-Device PvP"),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            "سجّل الدخول بحساب Google لإنشاء غرفة قتال أو الانضمام لكود صديقك على جهاز آخر بأمان.",
                            "Sign in with Google to create a battle room or join a friend's room code on another device."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            if (authError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(authError ?: "", style = MaterialTheme.typography.labelMedium, color = ErrorNeon)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    isSigningIn = true
                    authError = null
                    launchGoogleSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            isSigningIn = false
                            currentUser = Firebase.auth.currentUser
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                        onAuthCancelled = { isSigningIn = false }
                    )
                },
                enabled = !isSigningIn,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_sign_in_online_button")
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("تسجيل الدخول بحساب Google للعب أونلاين", "Sign in with Google for Online PvP"), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        return
    }

    val user = currentUser!!
    val uid = user.uid
    val displayName = user.displayName?.take(20) ?: "Fighter"

    var joinCodeInput by remember { mutableStateOf("") }
    var activeRoomCode by remember(uid) { mutableStateOf<String?>(null) }
    var liveRoom by remember(uid, activeRoomCode) { mutableStateOf<BattleRoom?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var rewardedRoom by remember { mutableStateOf<String?>(null) }

    // Real-time Firestore room listener
    LaunchedEffect(uid, activeRoomCode) {
        val code = activeRoomCode ?: return@LaunchedEffect
        repository.observeRoom(code)
            .catch { error ->
                if (error is CancellationException) throw error
                statusMsg = error.localizedMessage ?: "Room sync error"
            }
            .collect { room ->
                liveRoom = room
                if (room != null && room.status == "finished" && room.winnerId == uid && rewardedRoom != room.roomCode) {
                    rewardedRoom = room.roomCode
                    onBattleWon()
                }
            }
    }

    NeonGlassCard(borderColor = QuantumEmerald) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = QuantumEmerald, modifier = Modifier.size(18.dp))
                Text(
                    text = tr("متصل: $displayName", "Online: $displayName"),
                    style = MaterialTheme.typography.labelLarge,
                    color = QuantumEmerald
                )
            }
            IconButton(
                onClick = {
                    activeRoomCode = null
                    liveRoom = null
                    signOutFromGoogle(credentialManager, scope) { currentUser = null }
                }
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = tr("خروج", "Sign out"), tint = TextSecondary)
            }
        }

        if (activeRoomCode == null || liveRoom == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    busy = true
                    statusMsg = null
                    scope.launch {
                        val res = repository.createRoom(selectedFighter.id, displayName)
                        busy = false
                        res.onSuccess { code -> activeRoomCode = code }
                            .onFailure { e -> statusMsg = e.localizedMessage }
                    }
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = ViceMagenta, contentColor = TextPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_online_room_button")
            ) {
                Text(tr("إنشاء غرفة جديدة (جهاز 1)", "Create Battle Room (Device 1)"), style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = joinCodeInput,
                onValueChange = { joinCodeInput = it.uppercase().take(6) },
                singleLine = true,
                label = { Text(tr("كود الغرفة (6 أحرف)", "Room Code (6 chars)")) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("join_room_code_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    busy = true
                    statusMsg = null
                    scope.launch {
                        val res = repository.joinRoom(joinCodeInput, selectedFighter.id, displayName)
                        busy = false
                        res.onSuccess { code -> activeRoomCode = code }
                            .onFailure { e -> statusMsg = e.localizedMessage }
                    }
                },
                enabled = !busy && joinCodeInput.length == 6,
                border = BorderStroke(1.dp, CyberCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("join_online_room_button")
            ) {
                Text(tr("انضم إلى الغرفة (جهاز 2)", "Join Room (Device 2)"), color = CyberCyan, style = MaterialTheme.typography.labelLarge)
            }
        } else {
            val room = liveRoom!!
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepSlate,
                border = BorderStroke(1.dp, SovereignGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tr("شارك هذا الكود مع الجهاز الثاني:", "Share this code with Device 2:"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(room.roomCode, style = MaterialTheme.typography.displayMedium, color = SovereignGold, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = when (room.status) {
                            "waiting" -> tr("في انتظار دخول المنافس...", "Waiting for rival device...")
                            "active" -> tr("القتال المباشر جاري!", "LIVE BATTLE ACTIVE!")
                            else -> if (room.winnerId == uid) tr("لقد فزت بالنزال! +50,000 ذهب", "VICTORY! +50,000 Gold") else tr("انتهى النزال — حاول مجدداً", "Match Finished")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (room.status == "active") QuantumEmerald else CyberCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${room.hostName} (${room.hostHp})", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    LinearProgressIndicator(
                        progress = { (room.hostHp / 1000f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(8.dp)),
                        color = CyberCyan,
                        trackColor = DeepSlate
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("${room.guestName.ifEmpty { "..." }} (${room.guestHp})", style = MaterialTheme.typography.labelSmall, color = ViceMagenta)
                    LinearProgressIndicator(
                        progress = { (room.guestHp / 1000f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(8.dp)),
                        color = ViceMagenta,
                        trackColor = DeepSlate
                    )
                }
            }

            if (room.status == "active") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val t1 = GameCatalog.techniqueById(selectedFighter.slot1TechId)
                    val t2 = GameCatalog.techniqueById(selectedFighter.slot2TechId)
                    val t4 = GameCatalog.techniqueById(selectedFighter.slot4TechId)
                    val isInf = selectedFighter.id == ARHMAN_CHARACTER_ID
                    FightActionButton(Modifier.weight(1f), tr("هجوم", "Strike"), Icons.Rounded.FlashOn, CyberCyan) {
                        val dmg = if (isInf) 350 else (t1.power * 1.1f).toInt().coerceIn(20, 260)
                        scope.launch { repository.performAttack(room, t1.id, dmg) }
                    }
                    FightActionButton(Modifier.weight(1f), tr("انفجار", "Burst"), Icons.Rounded.Whatshot, ViceMagenta) {
                        val dmg = if (isInf) 450 else (t2.power * 1.25f).toInt().coerceIn(40, 320)
                        scope.launch { repository.performAttack(room, t2.id, dmg) }
                    }
                    FightActionButton(Modifier.weight(1f), tr("المجال", "Domain"), Icons.Rounded.AutoAwesome, SovereignGold) {
                        val dmg = if (isInf) 999 else t4.power.coerceIn(80, 350)
                        scope.launch { repository.performAttack(room, t4.id, dmg) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    val old = room.roomCode
                    activeRoomCode = null
                    liveRoom = null
                    if (room.hostId == uid && room.status == "waiting") {
                        scope.launch { repository.deleteRoom(old) }
                    }
                },
                border = BorderStroke(1.dp, GlassBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text(tr("مغادرة الغرفة", "Leave Room"), color = TextSecondary)
            }
        }

        if (statusMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(statusMsg ?: "", style = MaterialTheme.typography.labelSmall, color = ErrorNeon)
        }
    }
}
