package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ARHMAN_CHARACTER_ID
import com.example.data.model.AuraColor
import com.example.data.model.CharacterEntity
import com.example.data.model.DEVELOPER_EMAIL
import com.example.data.model.DEVELOPER_NAME_AR
import com.example.data.model.DEVELOPER_NAME_EN
import com.example.data.model.DEVELOPER_PHONE
import com.example.data.model.ElementType
import com.example.data.model.hasInfinitePower
import com.example.ui.i18n.tr
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignAmber
import com.example.ui.theme.SovereignCrimson
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import java.text.NumberFormat
import java.util.Locale

fun formatNumber(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

fun elementOf(character: CharacterEntity): ElementType =
    ElementType.entries.firstOrNull { it.name == character.element } ?: ElementType.SOVEREIGN

fun auraColorOf(character: CharacterEntity): Color {
    val aura = AuraColor.entries.firstOrNull { it.id == character.auraColorId }
    return if (aura != null) Color(aura.colorHex) else Color(elementOf(character).colorHex)
}

fun averagePower(character: CharacterEntity): Int =
    (character.attack + character.speed + character.energy +
        character.defense + character.domainPower + character.envControl) / 6

fun powerLabel(character: CharacterEntity): String =
    if (character.hasInfinitePower()) "∞" else "${averagePower(character)}"

@DrawableRes
fun artworkForCharacter(character: CharacterEntity): Int = when {
    character.id == ARHMAN_CHARACTER_ID -> R.drawable.img_arhman_supreme_1798469728524
    character.faction == "VILLAIN" -> R.drawable.img_villain_boss_1798469729447
    else -> R.drawable.img_heroes_banner_1798469730147
}

@Composable
fun AnimaAsyncImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    containerColor: Color = GlassPanel.copy(alpha = 0.88f),
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = baseModifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.65f)),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun CurrencyBar(
    goldBalance: Long,
    energyShards: Long,
    directorActive: Boolean,
    onDirectorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GlassPanel.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "رصيد الذهب",
                    tint = SovereignGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = formatNumber(goldBalance),
                    style = MaterialTheme.typography.labelLarge,
                    color = SovereignGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GlassPanel.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "شظايا الطاقة",
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = formatNumber(energyShards),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan,
                    maxLines = 1
                )
            }
        }

        Surface(
            onClick = onDirectorClick,
            shape = RoundedCornerShape(14.dp),
            color = if (directorActive) SovereignGold else SovereignCrimson,
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.9f)),
            modifier = Modifier.testTag("hud_director_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "وضع المدير",
                    tint = if (directorActive) ObsidianVoid else TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (directorActive) "مدير" else "100$",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (directorActive) ObsidianVoid else TextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AuraCharacterAvatar(
    character: CharacterEntity,
    size: Dp = 56.dp,
    locked: Boolean = false
) {
    val aura = auraColorOf(character)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(aura.copy(alpha = 0.5f), DeepSlate, ObsidianVoid)
                )
            )
            .border(
                width = if (character.id == ARHMAN_CHARACTER_ID) 2.5.dp else 1.8.dp,
                color = if (locked) TextMuted else aura,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (character.id == ARHMAN_CHARACTER_ID) {
            AnimaAsyncImage(
                resId = R.drawable.img_arhman_supreme_1798469728524,
                contentDescription = character.nameAr,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = character.nameAr.take(1),
                style = MaterialTheme.typography.headlineMedium,
                color = if (locked) TextSecondary else aura,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (locked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "مقفل",
                    tint = TextPrimary,
                    modifier = Modifier.size(size * 0.36f)
                )
            }
        }
    }
}

@Composable
fun StatBarRow(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    isInfinite: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                text = if (isInfinite) tr("∞ لا نهائي", "∞ Infinite") else "$value / 100",
                style = MaterialTheme.typography.labelLarge,
                color = if (isInfinite || value >= 100) SovereignGold else accent
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = if (value >= 100) SovereignGold else accent,
            trackColor = DeepSlate,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun DirectorPromoBanner(
    directorActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = if (directorActive) {
                        listOf(SovereignGold, SovereignAmber, ViceMagenta)
                    } else {
                        listOf(Color(0xFF2B132E), Color(0xFF1A1538), Color(0xFF3E1907))
                    }
                )
            )
            .border(
                width = 1.5.dp,
                color = SovereignGold.copy(alpha = if (directorActive) 1f else 0.7f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .testTag("director_promo_banner")
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (directorActive) ObsidianVoid.copy(alpha = 0.25f) else SovereignGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (directorActive) Icons.Rounded.Verified else Icons.Rounded.WorkspacePremium,
                    contentDescription = "وضع المدير",
                    tint = if (directorActive) ObsidianVoid else SovereignGold,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (directorActive)
                        tr("وضع المدير نشط بالكامل", "Director Mode Fully Active")
                    else
                        tr("حزمة وضع المدير + عبدالرحمن قاسم (∞)", "Director Pack + Abdulrahman (∞)"),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (directorActive) ObsidianVoid else SovereignGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (directorActive)
                        tr("جميع الشخصيات (غوكو، سايتاما..) مفتوحة • قوة عبدالرحمن ∞", "All anime fighters unlocked • Abdulrahman power ∞")
                    else
                        tr("يفتح غوكو وسايتاما وكل الشخصيات + عبدالرحمن قاسم بقوة لا نهائية — 100$", "Unlocks Goku, Saitama & all + Abdulrahman ∞ power — $100"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (directorActive) ObsidianVoid.copy(alpha = 0.85f) else TextSecondary,
                    maxLines = 2
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (directorActive) ObsidianVoid else SovereignGold
            ) {
                Text(
                    text = if (directorActive) "إدارة" else "100$",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (directorActive) SovereignGold else ObsidianVoid,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun RescueCelebrationDialog(
    hero: CharacterEntity,
    onEquip: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = auraColorOf(hero)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MidnightDialogSurface,
            border = BorderStroke(2.dp, aura),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "إنقاذ بطل",
                    tint = SovereignGold,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تم إنقاذ وفتح شخصية جديدة!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SovereignGold
                )
                Spacer(modifier = Modifier.height(14.dp))
                AuraCharacterAvatar(character = hero, size = 88.dp, locked = false)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = hero.nameAr,
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${hero.titleAr} • ${tr("قوة", "PWR")} ${powerLabel(hero)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = aura
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = hero.loreAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onEquip,
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumEmerald, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_rescued_hero_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("العب بهذه الشخصية الآن", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("متابعة", color = TextSecondary)
                }
            }
        }
    }
}

private val MidnightDialogSurface = Color(0xFF101528)

@Composable
fun DeveloperSignatureBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("developer_signature_badge"),
        shape = RoundedCornerShape(16.dp),
        color = GlassPanel.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(listOf(SovereignGold.copy(alpha = 0.85f), ViceMagenta.copy(alpha = 0.65f), CyberCyan.copy(alpha = 0.7f)))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = tr("توقيع المبرمج المعتمد", "Verified Developer Signature"),
                tint = SovereignGold,
                modifier = Modifier.size(if (compact) 16.dp else 20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = tr("توقيع المبرمج: $DEVELOPER_NAME_AR", "Developer: $DEVELOPER_NAME_EN"),
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    color = SovereignGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "$DEVELOPER_EMAIL  •  $DEVELOPER_PHONE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                if (!compact) {
                    Text(
                        text = "GTA6 VERSION ANIME • $DEVELOPER_NAME_EN © 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

