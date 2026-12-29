package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DistrictId
import com.example.data.model.MissionEntity
import com.example.ui.components.AnimaAsyncImage
import com.example.ui.components.AuraCharacterAvatar
import com.example.ui.components.CurrencyBar
import com.example.ui.components.DeveloperSignatureBadge
import com.example.ui.components.DirectorPromoBanner
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.auraColorOf
import com.example.ui.components.averagePower
import com.example.ui.components.formatNumber
import com.example.ui.components.powerLabel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.viewmodel.GameUiState

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onPlayOpenWorld: () -> Unit,
    onOpenArena: () -> Unit,
    onLaunchMission: (MissionEntity) -> Unit,
    onSelectDistrict: (DistrictId) -> Unit,
    onOpenDirector: () -> Unit,
    onOpenSkills: () -> Unit,
    onOpenRoster: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenTutorial: () -> Unit,
    onToggleSound: () -> Unit
) {
    val activeChar = uiState.activeCharacter
    val arhman = uiState.arhmanCharacter
    val isDirector = uiState.playerState.directorModeEnabled
    val nextMission = uiState.activeMission

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Utility Row: Language (AR/EN) + Tutorial Guide
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(12.dp),
                    color = GlassPanel,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("home_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (uiState.language == AppLanguage.AR) "English / EN" else "العربية / AR",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    onClick = onToggleSound,
                    shape = RoundedCornerShape(12.dp),
                    color = GlassPanel,
                    border = BorderStroke(1.dp, if (uiState.soundEnabled) QuantumEmerald.copy(alpha = 0.7f) else GlassBorder),
                    modifier = Modifier.testTag("home_sound_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = tr("الأصوات", "Sound"),
                            tint = if (uiState.soundEnabled) QuantumEmerald else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenTutorial,
                    shape = RoundedCornerShape(12.dp),
                    color = GlassPanel,
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("home_tutorial_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr("التعليمات", "Guide"),
                            style = MaterialTheme.typography.labelLarge,
                            color = SovereignGold
                        )
                    }
                }
            }
        }

        // Top Currency + Director Mode Pill
        item {
            CurrencyBar(
                goldBalance = uiState.playerState.goldBalance,
                energyShards = uiState.playerState.energyShards,
                directorActive = isDirector,
                onDirectorClick = onOpenDirector
            )
        }

        // AAA 3D Open-World Hero Key-Art Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(ViceMagenta, CyberCyan, SovereignGold)),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable(onClick = onPlayOpenWorld)
                    .testTag("home_hero_banner")
            ) {
                AnimaAsyncImage(
                    resId = R.drawable.img_anima_city_3d_1798469728379,
                    contentDescription = "GTA6 VERSION ANIME",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.25f), ObsidianVoid.copy(alpha = 0.93f))
                            )
                        )
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ViceMagenta,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = tr("نسخة الأنمي • عالم مفتوح 3D", "Anime Edition • 3D Open World"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "GTA6 VERSION ANIME",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = tr(
                            "بلا أسلحة ولا سيارات — تقنيات أنمي خاصة وقتال أونلاين بين جهازين",
                            "No guns or cars — anime techniques & live 2-device online PvP"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPlayOpenWorld,
                            colors = ButtonDefaults.buttonColors(containerColor = ViceMagenta, contentColor = TextPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("home_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("العالم المفتوح", "Open World"), style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onOpenArena,
                            border = BorderStroke(1.5.dp, CyberCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("home_arena_button")
                        ) {
                            Icon(Icons.Rounded.SportsMma, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("حلبة القتال", "Battle PvP"), color = CyberCyan, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Director Mode ($100) Banner
        item {
            DirectorPromoBanner(directorActive = isDirector, onClick = onOpenDirector)
        }

        // Quick Progress KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Groups,
                    accent = CyberCyan,
                    value = "${uiState.unlockedCount}/${uiState.characters.size}",
                    label = tr("شخصيات مفتوحة", "Unlocked")
                )
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Shield,
                    accent = QuantumEmerald,
                    value = "${uiState.completedMissionsCount}/${uiState.missions.size}",
                    label = tr("مهمات إنقاذ", "Rescues")
                )
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.AutoAwesome,
                    accent = SovereignGold,
                    value = "${uiState.playerState.totalDestroyedProps}",
                    label = tr("تفاعل بيئي", "Destroyed")
                )
            }
        }

        // Supreme Character Spotlight: عبدالرحمن قاسم (∞)
        if (arhman != null) {
            item {
                val unlocked = arhman.isUnlocked || isDirector
                Surface(
                    onClick = onOpenDirector,
                    shape = RoundedCornerShape(24.dp),
                    color = DeepSlate,
                    border = BorderStroke(1.8.dp, SovereignGold),
                    modifier = Modifier.fillMaxWidth().testTag("home_arhman_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF281E0B), DeepSlate, Color(0xFF260D1E))))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AnimaAsyncImage(
                            resId = R.drawable.img_arhman_supreme_1798469728524,
                            contentDescription = "عبدالرحمن قاسم",
                            modifier = Modifier
                                .size(width = 96.dp, height = 122.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, SovereignGold, RoundedCornerShape(16.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                                Text(tr("قوة لا نهائية ∞ في عالم الأنمي", "Infinite Power ∞ Sovereign"), style = MaterialTheme.typography.labelMedium, color = SovereignGold)
                            }
                            Text(
                                text = tr(arhman.nameAr, "Abdulrahman Khasim"),
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr("القوة: ∞ لا نهائية • مجال عبدالرحمن اللانهائي", "Power: ∞ Infinite • Infinite Domain"),
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (unlocked) QuantumEmerald else SovereignGold
                            ) {
                                Text(
                                    text = if (unlocked) tr("مفتوح للعب الآن", "Unlocked Now") else tr("وضع المدير • 100$", "Director Pack • $100"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Character & Quick Skill Customization
        if (activeChar != null) {
            item {
                NeonGlassCard(borderColor = auraColorOf(activeChar)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AuraCharacterAvatar(character = activeChar, size = 60.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("شخصيتك النشطة", "Active Fighter"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(activeChar.nameAr, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                "${activeChar.titleAr} • ${tr("قوة", "PWR")} ${powerLabel(activeChar)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = auraColorOf(activeChar)
                            )
                        }
                        Surface(
                            onClick = onOpenSkills,
                            shape = RoundedCornerShape(12.dp),
                            color = auraColorOf(activeChar).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, auraColorOf(activeChar)),
                            modifier = Modifier.testTag("home_customize_skills_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = auraColorOf(activeChar), modifier = Modifier.size(16.dp))
                                Text(tr("المهارات", "Skills"), style = MaterialTheme.typography.labelLarge, color = auraColorOf(activeChar))
                            }
                        }
                    }
                }
            }
        }

        // Current Story & Rescue Mission
        if (nextMission != null) {
            item {
                NeonGlassCard(borderColor = ViceMagenta, onClick = { onLaunchMission(nextMission) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("الفصل ${nextMission.chapter} • مهمة إنقاذ نشطة", "Chapter ${nextMission.chapter} • Rescue Mission"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ViceMagenta
                        )
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = ViceMagenta)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(nextMission.titleAr, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(nextMission.objectiveAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr("المكافأة: +${formatNumber(nextMission.rewardGold)} ذهب + فتح البطل المنقَذ", "Reward: +${formatNumber(nextMission.rewardGold)} Gold + Hero Unlock"),
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold
                    )
                }
            }
        }

        // Anime Worlds Strip (Each world has its own villain & rescue mission)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("عوالم الأنمي ومهمات الإنقاذ", "Anime Worlds & Rescues"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    tr("عرض الأبطال", "Roster"),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan,
                    modifier = Modifier.clickable(onClick = onOpenRoster)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DistrictId.entries) { d ->
                    val worldMission = uiState.missions.firstOrNull { it.id == d.rescueMissionId }
                    Surface(
                        onClick = {
                            onSelectDistrict(d)
                            onPlayOpenWorld()
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = GlassPanel,
                        border = BorderStroke(1.3.dp, Color(d.accentHex).copy(alpha = 0.8f)),
                        modifier = Modifier.width(226.dp).testTag("world_card_${d.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(d.accentHex))
                                )
                                Text(
                                    tr(d.nameAr, d.nameEn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                d.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(d.villainAccentHex).copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color(d.villainAccentHex).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = tr("الشرير: ${d.villainNameAr}", "Villain: ${d.villainNameEn}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(d.villainAccentHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (worldMission != null) {
                                Text(
                                    text = if (worldMission.isCompleted)
                                        tr("✓ تم إنقاذ بطل هذا العالم", "✓ World Hero Rescued")
                                    else
                                        worldMission.objectiveAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (worldMission.isCompleted) QuantumEmerald else SovereignGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Developer Signature Footer
        item {
            DeveloperSignatureBadge()
        }
    }
}

@Composable
private fun MiniStatCard(
    icon: ImageVector,
    accent: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = GlassPanel.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        }
    }
}
