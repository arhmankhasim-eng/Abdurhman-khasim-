package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.tr
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta

enum class ControlButtonStyle(val id: String, val labelAr: String, val labelEn: String) {
    NEON_CIRCLE("circle", "دائري نيون", "Neon Circle"),
    ROUNDED_PAD("rounded", "مربع عصري", "Rounded Pad"),
    TACTICAL_HEX("cut", "تكتيكي حاد", "Tactical Cut"),
    ARCADE_PILL("pill", "أركيد عريض", "Arcade Pill");

    fun shape(): Shape = when (this) {
        NEON_CIRCLE -> CircleShape
        ROUNDED_PAD -> RoundedCornerShape(16.dp)
        TACTICAL_HEX -> CutCornerShape(14.dp)
        ARCADE_PILL -> RoundedCornerShape(30.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlSettingsSheet(
    currentStyle: ControlButtonStyle,
    buttonScale: Float,
    buttonOpacity: Float,
    swapControls: Boolean,
    onSelectStyle: (ControlButtonStyle) -> Unit,
    onScaleChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onSwapToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightAbyss,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Gamepad, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(26.dp))
                    Text(
                        text = tr("تخصيص شكل وحجم الأزرار", "Customize Control Buttons"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("إغلاق", "Close"), tint = TextSecondary)
                }
            }

            // Style Picker
            Text(tr("اختر نوع وشكل الأزرار:", "Choose Button Style:"), style = MaterialTheme.typography.labelLarge, color = SovereignGold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ControlButtonStyle.entries) { style ->
                    val selected = style == currentStyle
                    Surface(
                        onClick = { onSelectStyle(style) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CyberCyan.copy(alpha = 0.2f) else GlassPanel,
                        border = BorderStroke(1.5.dp, if (selected) CyberCyan else GlassBorder),
                        modifier = Modifier.testTag("btn_style_${style.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = style.shape(),
                                color = ViceMagenta.copy(alpha = 0.28f),
                                border = BorderStroke(1.5.dp, if (selected) CyberCyan else ViceMagenta),
                                modifier = Modifier.size(width = if (style == ControlButtonStyle.ARCADE_PILL) 56.dp else 44.dp, height = 40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.FlashOn, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = tr(style.labelAr, style.labelEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) CyberCyan else TextSecondary
                            )
                        }
                    }
                }
            }

            // Scale Slider
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("حجم الأزرار", "Button Size"), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text("${(buttonScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                }
                Slider(
                    value = buttonScale,
                    onValueChange = onScaleChange,
                    valueRange = 0.8f..1.3f,
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                )
            }

            // Opacity Slider
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("شفافية الأزرار", "Button Opacity"), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text("${(buttonOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = SovereignGold)
                }
                Slider(
                    value = buttonOpacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.45f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = SovereignGold, activeTrackColor = SovereignGold)
                )
            }

            // Swap Left/Right Handedness
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepSlate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ViceMagenta)
                        Text(tr("تبديل جهة عصا التحكم والأزرار", "Swap Joystick & Buttons Side"), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                    Switch(
                        checked = swapControls,
                        onCheckedChange = onSwapToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = ViceMagenta),
                        modifier = Modifier.testTag("swap_controls_switch")
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(tr("حفظ وتطبيق في اللعب", "Save & Apply Controls"), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
