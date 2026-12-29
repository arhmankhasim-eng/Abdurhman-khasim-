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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AuraColor
import com.example.data.model.GameCatalog
import com.example.data.model.MAX_STAT_VALUE
import com.example.data.model.TechniqueCategory
import com.example.ui.components.AuraCharacterAvatar
import com.example.ui.components.CurrencyBar
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatBarRow
import com.example.ui.components.auraColorOf
import com.example.data.model.hasInfinitePower
import com.example.ui.components.averagePower
import com.example.ui.components.powerLabel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.theme.VoidViolet
import com.example.ui.viewmodel.GameUiState

private data class StatSpec(val key: String, val labelAr: String, val value: Int, val color: Color)

@Composable
fun SkillsScreen(
    uiState: GameUiState,
    onSelectCharacter: (String) -> Unit,
    onUpgradeStat: (String, String) -> Unit,
    onMaxAllStats: (String) -> Unit,
    onChangeAura: (String, String) -> Unit,
    onEquipTechnique: (String, TechniqueCategory, String) -> Unit,
    onOpenDirector: () -> Unit
) {
    val isDirector = uiState.playerState.directorModeEnabled
    val selectedChar = uiState.characters.firstOrNull { it.id == uiState.selectedSkillCharacterId }
        ?: uiState.activeCharacter ?: return
    val aura = auraColorOf(selectedChar)

    var pickerCategory by remember { mutableStateOf<TechniqueCategory?>(null) }

    val statList = listOf(
        StatSpec("attack", "الهجوم الخارق", selectedChar.attack, ViceMagenta),
        StatSpec("speed", "السرعة والتنقل", selectedChar.speed, CyberCyan),
        StatSpec("energy", "مخزون الطاقة", selectedChar.energy, QuantumEmerald),
        StatSpec("defense", "الدفاع والصلابة", selectedChar.defense, VoidViolet),
        StatSpec("domainPower", "قوة المجال المطلق", selectedChar.domainPower, SovereignGold),
        StatSpec("envControl", "التفاعل البيئي", selectedChar.envControl, Color(0xFFFF6D00))
    )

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
                text = "استوديو تخصيص المهارات والهالة",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.characters, key = { it.id }) { character ->
                    val selected = character.id == selectedChar.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCharacter(character.id) }
                            .padding(4.dp)
                    ) {
                        AuraCharacterAvatar(
                            character = character,
                            size = 54.dp,
                            locked = !character.isUnlocked && !isDirector
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = character.nameAr.split(" ").first(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) auraColorOf(character) else TextSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Character Power Summary & Director Max Button
        item {
            NeonGlassCard(borderColor = aura) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AuraCharacterAvatar(character = selectedChar, size = 66.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedChar.nameAr, style = MaterialTheme.typography.headlineMedium, color = aura)
                        Text(
                            if (selectedChar.hasInfinitePower()) "القوة الكلية: ∞ لا نهائية"
                            else "متوسط القوة الكلي: ${powerLabel(selectedChar)} / 100",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedChar.hasInfinitePower()) SovereignGold else TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (isDirector) {
                    Button(
                        onClick = { onMaxAllStats(selectedChar.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("max_all_stats_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("رفع جميع السمات للحد الأقصى (وضع المدير)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Aura Color Customizer
        item {
            NeonGlassCard(borderColor = GlassBorder) {
                Text("لون هالة الطاقة في العالم المفتوح", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AuraColor.entries.forEach { auraOption ->
                        val selected = selectedChar.auraColorId == auraOption.id
                        val c = Color(auraOption.colorHex)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(c.copy(alpha = if (selected) 1f else 0.65f))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) TextPrimary else GlassBorder,
                                    shape = CircleShape
                                )
                                .clickable { onChangeAura(selectedChar.id, auraOption.id) }
                                .testTag("aura_color_${auraOption.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = auraOption.labelAr, tint = ObsidianVoid)
                            }
                        }
                    }
                }
            }
        }

        // 6 Upgradeable Stats
        item {
            NeonGlassCard(borderColor = GlassBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("السمات القتالية", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = if (isDirector) "ترقية مجانية" else "1,500 ذهب / +5",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    statList.forEach { spec ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatBarRow(
                                label = spec.labelAr,
                                value = spec.value,
                                accent = spec.color,
                                modifier = Modifier.weight(1f),
                                isInfinite = selectedChar.hasInfinitePower()
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (spec.value >= MAX_STAT_VALUE) DeepSlate else spec.color.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, if (spec.value >= MAX_STAT_VALUE) GlassBorder else spec.color)
                            ) {
                                IconButton(
                                    onClick = { onUpgradeStat(selectedChar.id, spec.key) },
                                    enabled = spec.value < MAX_STAT_VALUE,
                                    modifier = Modifier.testTag("upgrade_stat_${spec.key}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "ترقية ${spec.labelAr}",
                                        tint = if (spec.value >= MAX_STAT_VALUE) TextSecondary else spec.color
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4 Technique Loadout Slots
        item {
            Text(
                text = "تجهيز التقنيات الخاصة (بديل الأسلحة والسيارات)",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            val slots = listOf(
                TechniqueCategory.STRIKE to GameCatalog.techniqueById(selectedChar.slot1TechId),
                TechniqueCategory.BURST to GameCatalog.techniqueById(selectedChar.slot2TechId),
                TechniqueCategory.MOBILITY to GameCatalog.techniqueById(selectedChar.slot3TechId),
                TechniqueCategory.ULTIMATE to GameCatalog.techniqueById(selectedChar.slot4TechId)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                slots.forEach { (category, tech) ->
                    val techColor = Color(tech.element.colorHex)
                    NeonGlassCard(
                        borderColor = techColor,
                        onClick = { pickerCategory = category },
                        modifier = Modifier.testTag("technique_slot_${category.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(category.labelAr, style = MaterialTheme.typography.labelSmall, color = techColor)
                                Text(tech.nameAr, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(tech.descAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text(
                                    "القوة ${tech.power} • الطاقة ${tech.energyCost} • ${tech.element.labelAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignGold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "تغيير التقنية", tint = techColor)
                        }
                    }
                }
            }
        }
    }

    pickerCategory?.let { category ->
        TechniquePickerSheet(
            category = category,
            onPick = { techId ->
                onEquipTechnique(selectedChar.id, category, techId)
                pickerCategory = null
            },
            onDismiss = { pickerCategory = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TechniquePickerSheet(
    category: TechniqueCategory,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = remember(category) { GameCatalog.techniquesForCategory(category) }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SovereignGold)
                Text("اختر ${category.labelAr}", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            }
            options.forEach { tech ->
                val c = Color(tech.element.colorHex)
                NeonGlassCard(
                    borderColor = c,
                    onClick = { onPick(tech.id) }
                ) {
                    Text(tech.nameAr, style = MaterialTheme.typography.titleLarge, color = c)
                    Text(tech.descAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "القوة ${tech.power} • التكلفة ${tech.energyCost} • ${tech.element.labelAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold
                    )
                }
            }
        }
    }
}
