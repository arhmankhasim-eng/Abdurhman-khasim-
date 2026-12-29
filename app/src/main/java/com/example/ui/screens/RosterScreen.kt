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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.CharacterEntity
import com.example.data.model.Faction
import com.example.data.model.GameCatalog
import com.example.ui.components.AnimaAsyncImage
import com.example.ui.components.AuraCharacterAvatar
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatBarRow
import com.example.ui.components.artworkForCharacter
import com.example.ui.components.auraColorOf
import com.example.data.model.hasInfinitePower
import com.example.ui.components.averagePower
import com.example.ui.components.elementOf
import com.example.ui.components.powerLabel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.viewmodel.GameUiState

private enum class RosterFilter(val labelAr: String) {
    ALL("الكل"),
    SUPREME("الأسطوري"),
    HERO("الأبطال"),
    VILLAIN("الأشرار")
}

@Composable
fun RosterScreen(
    uiState: GameUiState,
    onSelectActive: (CharacterEntity) -> Unit,
    onCustomizeSkills: (String) -> Unit,
    onOpenDirector: () -> Unit,
    onOpenMissions: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(RosterFilter.ALL) }
    var inspectedChar by remember { mutableStateOf<CharacterEntity?>(null) }
    val isDirector = uiState.playerState.directorModeEnabled

    val filtered = remember(uiState.characters, selectedFilter) {
        when (selectedFilter) {
            RosterFilter.ALL -> uiState.characters
            RosterFilter.SUPREME -> uiState.characters.filter { it.faction == Faction.SUPREME.name }
            RosterFilter.HERO -> uiState.characters.filter { it.faction == Faction.HERO.name }
            RosterFilter.VILLAIN -> uiState.characters.filter { it.faction == Faction.VILLAIN.name }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "قائمة الأبطال والأشرار",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                ) {
                    AnimaAsyncImage(
                        resId = R.drawable.img_heroes_banner_1798469730147,
                        contentDescription = "فريق أبطال أنيما سيتي",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Text(
                        text = "افتح كل بطل بإنقاذه من الأشرار أو فعّل وضع المدير لفتح الجميع فوراً",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RosterFilter.entries) { filter ->
                        val active = filter == selectedFilter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ViceMagenta else GlassPanel,
                            border = BorderStroke(1.dp, if (active) ViceMagenta else GlassBorder),
                            modifier = Modifier.testTag("roster_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) TextPrimary else TextSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { character ->
            val unlocked = character.isUnlocked || isDirector
            val isActive = character.id == uiState.playerState.activeCharacterId
            val aura = auraColorOf(character)
            val isArhman = character.id == ARHMAN_CHARACTER_ID

            NeonGlassCard(
                borderColor = when {
                    isArhman -> SovereignGold
                    isActive -> QuantumEmerald
                    unlocked -> aura
                    else -> GlassBorder
                },
                containerColor = if (isArhman) Color(0xFF1F180A) else GlassPanel.copy(alpha = 0.88f),
                onClick = { inspectedChar = character },
                modifier = Modifier.testTag("roster_card_${character.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AuraCharacterAvatar(character = character, size = 62.dp, locked = !unlocked)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isArhman) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = character.nameAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isArhman) SovereignGold else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (isActive) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "نشط", tint = QuantumEmerald, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = "${character.titleAr} • ${elementOf(character).labelAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = aura
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepSlate
                            ) {
                                Text(
                                    text = if (character.hasInfinitePower()) "قوة لا نهائية ∞" else "قوة ${powerLabel(character)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (character.hasInfinitePower() || averagePower(character) >= 95) SovereignGold else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            when {
                                !unlocked && character.isPremium -> {
                                    Text(
                                        text = "مدفوع • ${character.priceLabel ?: "100$"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SovereignGold
                                    )
                                }
                                !unlocked -> {
                                    Text(
                                        text = "يُفتح عبر مهمة الإنقاذ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                else -> {
                                    Text(
                                        text = "مفتوح للعب",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = QuantumEmerald
                                    )
                                }
                            }
                        }
                    }
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) aura else TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    inspectedChar?.let { character ->
        val freshChar = uiState.characters.firstOrNull { it.id == character.id } ?: character
        CharacterDetailSheet(
            character = freshChar,
            unlocked = freshChar.isUnlocked || isDirector,
            onPlay = {
                inspectedChar = null
                onSelectActive(freshChar)
            },
            onCustomize = {
                inspectedChar = null
                onCustomizeSkills(freshChar.id)
            },
            onOpenDirector = {
                inspectedChar = null
                onOpenDirector()
            },
            onOpenMissions = {
                inspectedChar = null
                onOpenMissions()
            },
            onDismiss = { inspectedChar = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterDetailSheet(
    character: CharacterEntity,
    unlocked: Boolean,
    onPlay: () -> Unit,
    onCustomize: () -> Unit,
    onOpenDirector: () -> Unit,
    onOpenMissions: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = auraColorOf(character)
    val t1 = GameCatalog.techniqueById(character.slot1TechId)
    val t4 = GameCatalog.techniqueById(character.slot4TechId)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightAbyss,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, aura, RoundedCornerShape(20.dp))
            ) {
                AnimaAsyncImage(
                    resId = artworkForCharacter(character),
                    contentDescription = character.nameAr,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f)))
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(character.nameAr, style = MaterialTheme.typography.displayMedium, color = aura)
                    Text("${character.titleAr} • ${elementOf(character).labelAr}", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }

            Text(character.loreAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

            val isInf = character.hasInfinitePower()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatBarRow("الهجوم الخارق", character.attack, ViceMagenta, isInfinite = isInf)
                StatBarRow("السرعة والاندفاع", character.speed, CyberCyan, isInfinite = isInf)
                StatBarRow("الطاقة والتشاكرا", character.energy, QuantumEmerald, isInfinite = isInf)
                StatBarRow("التفاعل البيئي", character.envControl, SovereignGold, isInfinite = isInf)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepSlate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("التقنية الأساسية: ${t1.nameAr}", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                    Text("المجال المطلق: ${t4.nameAr}", style = MaterialTheme.typography.labelLarge, color = SovereignGold)
                }
            }

            if (unlocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = aura, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("اختيار للعب", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onCustomize,
                        border = BorderStroke(1.dp, aura),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = aura)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("المهارات", color = aura, style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else if (character.isPremium) {
                Button(
                    onClick = onOpenDirector,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("فتح ضمن وضع المدير (100$)", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onOpenMissions,
                    colors = ButtonDefaults.buttonColors(containerColor = ViceMagenta, contentColor = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("انتقل إلى مهمة الإنقاذ لفتح الشخصية", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
