package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DistrictId
import com.example.data.model.MissionEntity
import com.example.ui.components.AnimaAsyncImage
import com.example.ui.components.CurrencyBar
import com.example.ui.components.DeveloperSignatureBadge
import com.example.ui.components.DirectorPromoBanner
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.formatNumber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.viewmodel.GameUiState

@Composable
fun MissionsScreen(
    uiState: GameUiState,
    onLaunchMission: (MissionEntity) -> Unit,
    onOpenDirector: () -> Unit,
    onResetProgress: () -> Unit
) {
    val isDirector = uiState.playerState.directorModeEnabled

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CurrencyBar(
                goldBalance = uiState.playerState.goldBalance,
                energyShards = uiState.playerState.energyShards,
                directorActive = isDirector,
                onDirectorClick = onOpenDirector
            )
        }

        item {
            Text(
                text = "القصة ومهمات إنقاذ الأبطال",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.5.dp, ViceMagenta.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            ) {
                AnimaAsyncImage(
                    resId = R.drawable.img_villain_boss_1798469729447,
                    contentDescription = "مواجهة زعماء الأشرار في أنيما سيتي",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.9f)))
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "كل بطل تنقذه ينضم إليك فوراً!",
                        style = MaterialTheme.typography.titleLarge,
                        color = SovereignGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "مكتمل: ${uiState.completedMissionsCount} من ${uiState.missions.size} فصول",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        item {
            DirectorPromoBanner(directorActive = isDirector, onClick = onOpenDirector)
        }

        items(uiState.missions, key = { it.id }) { mission ->
            val district = DistrictId.entries.firstOrNull { it.id == mission.districtId } ?: DistrictId.CENTRAL_NEON
            val rescuedHero = uiState.characters.firstOrNull { it.id == mission.rescueCharacterId }

            NeonGlassCard(
                borderColor = if (mission.isCompleted) QuantumEmerald else Color(district.accentHex),
                modifier = Modifier.testTag("mission_card_${mission.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(district.accentHex).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "الفصل ${mission.chapter} • ${district.nameAr} • الشرير: ${district.villainNameAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(district.accentHex),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (mission.isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = QuantumEmerald, modifier = Modifier.size(18.dp))
                            Text("مكتمل", style = MaterialTheme.typography.labelMedium, color = QuantumEmerald)
                        }
                    } else {
                        Text("قوة مطلوبة ${mission.recommendedPower}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(mission.titleAr, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(mission.storyIntroAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepSlate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = "فتح: ${rescuedHero?.nameAr ?: "بطل"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberCyan
                            )
                        }
                        Text(
                            text = "+${formatNumber(mission.rewardGold)} ذهب",
                            style = MaterialTheme.typography.labelLarge,
                            color = SovereignGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onLaunchMission(mission) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mission.isCompleted) DeepSlate else ViceMagenta,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("launch_mission_${mission.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (mission.isCompleted) "إعادة المهمة في العالم المفتوح" else "انطلاق للمهمة وإنقاذ البطل",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onResetProgress,
                border = BorderStroke(1.dp, GlassBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إعادة ضبط تقدم القصة واللعبة", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(10.dp))
            DeveloperSignatureBadge()
        }
    }
}
