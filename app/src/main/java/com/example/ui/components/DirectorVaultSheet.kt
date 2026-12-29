package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DIRECTOR_PRICE_LABEL
import com.example.data.model.MAX_ENERGY_SHARDS
import com.example.data.model.MAX_GOLD_BALANCE
import com.example.ui.i18n.tr
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectorVaultSheet(
    directorUnlocked: Boolean,
    directorEnabled: Boolean,
    onUnlockWithPassword: (String) -> Boolean,
    onToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var passwordInput by remember { mutableStateOf("") }
    var wrongPasswordError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(28.dp))
                    Text(
                        text = tr("خزنة وضع المدير الأسطوري", "Director Mode Vault"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SovereignGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("إغلاق", "Close"), tint = TextSecondary)
                }
            }

            // Arhman Supreme Portrait Showcase
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(2.dp, SovereignGold, RoundedCornerShape(22.dp))
            ) {
                AnimaAsyncImage(
                    resId = R.drawable.img_arhman_supreme_1798469728524,
                    contentDescription = "عبدالرحمن قاسم — Abdulrahman Khasim",
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.25f), ObsidianVoid.copy(alpha = 0.92f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SovereignGold,
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        text = tr("قوة لا نهائية ∞ • $DIRECTOR_PRICE_LABEL", "Infinite Power ∞ • $DIRECTOR_PRICE_LABEL"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianVoid,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Text(
                        text = tr("عبدالرحمن قاسم", "Abdulrahman Khasim"),
                        style = MaterialTheme.typography.displayMedium,
                        color = SovereignGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = tr("السيادة المطلقة • قوة لا نهائية (∞) لا تُقهر", "Absolute Sovereignty • Infinite Power (∞)"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DirectorPerkRow(
                    icon = Icons.Rounded.Groups,
                    accent = ViceMagenta,
                    title = tr("فتح جميع شخصيات الأنمي بكامل قوتها", "Unlock All Anime Fighters Maxed"),
                    subtitle = tr("عبدالرحمن قاسم (∞)، غوكو، سايتاما، ناروتو، لوفي، غوجو، زورو، فريزا، مادارا، سوكونا.", "Abdulrahman (∞), Goku, Saitama, Naruto, Luffy, Gojo, Zoro, Frieza, Madara & Sukuna.")
                )
                DirectorPerkRow(
                    icon = Icons.Rounded.Speed,
                    accent = CyberCyan,
                    title = tr("أعلى السمات المسموحة والرصيد الأقصى", "Max Stats & Maximum Balance"),
                    subtitle = "${formatNumber(MAX_GOLD_BALANCE)} • ${formatNumber(MAX_ENERGY_SHARDS)}"
                )
            }

            if (directorUnlocked) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GlassPanel,
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = SovereignGold)
                            Column {
                                Text(tr("حالة وضع المدير", "Director Mode Status"), style = MaterialTheme.typography.titleMedium, color = SovereignGold)
                                Text(
                                    if (directorEnabled) tr("نشط — جميع الشخصيات بكامل قوتها", "Active — Full Power Unlocked")
                                    else tr("متوقف مؤقتاً", "Paused"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = directorEnabled,
                            onCheckedChange = onToggle,
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = SovereignGold),
                            modifier = Modifier.testTag("director_mode_switch")
                        )
                    }
                }
            } else {
                // Director Password Unlock Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepSlate,
                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = tr("أدخل كلمة سر وضع المدير", "Enter Director Mode Password"),
                                style = MaterialTheme.typography.titleMedium,
                                color = SovereignGold
                            )
                        }
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it.trim()
                                wrongPasswordError = false
                            },
                            singleLine = true,
                            isError = wrongPasswordError,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            label = { Text(tr("كلمة السر", "Password")) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SovereignGold,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                errorBorderColor = ErrorNeon
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("director_password_input")
                        )
                        if (wrongPasswordError) {
                            Text(
                                text = tr("كلمة السر غير صحيحة، حاول مرة أخرى.", "Incorrect password, please try again."),
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorNeon
                            )
                        }
                        Button(
                            onClick = {
                                val ok = onUnlockWithPassword(passwordInput)
                                if (!ok) wrongPasswordError = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("activate_director_button")
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr("فتح وضع المدير وجميع الشخصيات بكامل قوتها", "Unlock Director Mode & Full Roster"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GlassPanel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr("قيمة الحزمة المعروضة $DIRECTOR_PRICE_LABEL — لا يتم خصم أي أموال حقيقية داخل التطبيق.", "Display price is $DIRECTOR_PRICE_LABEL — no real charges are made in-app."),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (directorUnlocked && directorEnabled) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = QuantumEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, QuantumEmerald.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = QuantumEmerald)
                        Text(
                            text = tr("وضع المدير نشط! جميع الشخصيات وعبدالرحمن قاسم (∞) بكامل قوتها.", "Director Mode active! All fighters & Abdulrahman (∞) at full power."),
                            style = MaterialTheme.typography.labelLarge,
                            color = QuantumEmerald
                        )
                    }
                }
            }

            DeveloperSignatureBadge(compact = true)
        }
    }
}

@Composable
private fun DirectorPerkRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlassPanel.copy(alpha = 0.8f))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
