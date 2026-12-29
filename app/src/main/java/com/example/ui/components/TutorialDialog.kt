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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.i18n.tr
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceMagenta
import com.example.ui.theme.VoidViolet

private data class TutorialStep(
    val icon: ImageVector,
    val accent: Color,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val tipAr: String,
    val tipEn: String
)

private val tutorialSteps = listOf(
    TutorialStep(
        icon = Icons.Rounded.FlashOn,
        accent = CyberCyan,
        titleAr = "1. الحركة والاندفاع الخارق (بديل السيارات)",
        titleEn = "1. Movement & Dash (No Cars Needed)",
        bodyAr = "استخدم عصا التحكم للتحرك داخل العالم المفتوح، واضغط زر (اندفاع) للانطلاق بسرعة البرق عبر شوارع المدينة الضوئية مع أثر هالة ثلاثية الأبعاد.",
        bodyEn = "Use the virtual joystick to roam the neon metropolis, and press Dash to teleport across avenues with elemental energy trails instead of driving cars.",
        tipAr = "نصيحة: غيّر الجاذبية والطقس من الشريط العلوي لتجربة حركة مختلفة!",
        tipEn = "Tip: Toggle Low Gravity and Weather from the top bar for dynamic traversal!"
    ),
    TutorialStep(
        icon = Icons.Rounded.AutoAwesome,
        accent = ViceMagenta,
        titleAr = "2. التقنيات الأربعة الخاصة (بديل الأسلحة)",
        titleEn = "2. Four Anime Techniques (No Guns)",
        bodyAr = "تمتلك كل شخصية 4 تقنيات: هجوم سريع، انفجار طاقي، اندفاع للتنقل، والمجال المطلق. يمكنك تخصيص وتغيير كل تقنية بحرية من استوديو المهارات.",
        bodyEn = "Every fighter equips 4 anime slots: Quick Strike, Energy Burst, Mobility Dash, and Ultimate Domain. Customize every slot freely inside the Skills Studio.",
        tipAr = "نصيحة: ارفع السمات الستة حتى 100/100 لمضاعفة قوة الضربات!",
        tipEn = "Tip: Upgrade all 6 attributes to 100/100 to amplify technique damage!"
    ),
    TutorialStep(
        icon = Icons.Rounded.Shield,
        accent = QuantumEmerald,
        titleAr = "3. المهمات وإنقاذ الأبطال وتدمير البيئة",
        titleEn = "3. Story Missions, Rescues & Physics",
        bodyAr = "حطّم بلورات الطاقة وأبراج النيون لجمع ذهب إضافي وإشعال المؤثرات البيئية. عند هزيمة الشرير ينكسر القفص ويُفتح البطل المنقَذ تلقائياً للعب.",
        bodyEn = "Shatter energy crystals and neon towers for bonus gold and crater debris. Defeating a district villain shatters the cage and permanently unlocks the rescued hero.",
        tipAr = "نصيحة: كل فصل قصة يمنحك عملات ذهبية وشخصية جديدة!",
        tipEn = "Tip: Every story chapter awards gold shards and unlocks a new playable fighter!"
    ),
    TutorialStep(
        icon = Icons.Rounded.SportsMma,
        accent = VoidViolet,
        titleAr = "4. القتال العادي والثنائي والأونلاين بين جهازين",
        titleEn = "4. Vs CPU, Local 2P & Online 2-Device",
        bodyAr = "من تبويب (القتال) يمكنك خوض معركة عادية ضد الذكاء الاصطناعي، أو قتال صديقك على نفس الشاشة، أو إنشاء/دخول غرفة بكود من 6 أحرف للقتال عبر الإنترنت بين جهازين.",
        bodyEn = "Inside the Arena tab, battle Vs CPU, fight a friend in Local 2-Player mode on the same device, or create/join a 6-character code room for live Online 2-Device PvP.",
        tipAr = "نصيحة: اللعب عبر الإنترنت يتطلب تسجيل الدخول بحساب Google لحماية الغرف.",
        tipEn = "Tip: Online 2-Device rooms use Google Sign-In & Firestore for real-time sync."
    ),
    TutorialStep(
        icon = Icons.Rounded.WorkspacePremium,
        accent = SovereignGold,
        titleAr = "5. وضع المدير والشخصية الأسطورية عبدالرحمن قاسم (∞)",
        titleEn = "5. Director Mode & Abdulrahman Khasim (∞)",
        bodyAr = "حزمة وضع المدير (100$ معاينة داخل اللعبة) تفتح جميع شخصيات الأنمي (غوكو، سايتاما، ناروتو، لوفي، غوجو...) مع أقوى شخصية: عبدالرحمن قاسم بقوة لا نهائية (∞) ورصيد 999,999,999.",
        bodyEn = "Director Mode ($100 in-app preview) unlocks every anime fighter (Goku, Saitama, Naruto, Luffy, Gojo...) plus Abdulrahman Khasim with infinite power (∞) and 999,999,999 balance.",
        tipAr = "نصيحة: يمكنك تبديل اللغة العربية / الإنجليزية في أي وقت من الزر العلوي.",
        tipEn = "Tip: Switch between Arabic and English anytime from the top language button."
    )
)

@Composable
fun TutorialGuideDialog(
    onDismiss: () -> Unit,
    onJumpToWorld: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val step = tutorialSteps[stepIndex]
    val progress = (stepIndex + 1f) / tutorialSteps.size

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MidnightAbyss,
            border = BorderStroke(1.8.dp, step.accent),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("نظام التعليمات والتدريب", "Tutorial & Controls Guide"),
                        style = MaterialTheme.typography.titleLarge,
                        color = SovereignGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr("إغلاق", "Close"), tint = TextSecondary)
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = step.accent,
                    trackColor = DeepSlate,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(step.accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(step.icon, contentDescription = null, tint = step.accent, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = tr(step.titleAr, step.titleEn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = tr(step.bodyAr, step.bodyEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepSlate,
                    border = BorderStroke(1.dp, step.accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(step.tipAr, step.tipEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = step.accent,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (stepIndex > 0) stepIndex -= 1 else onDismiss() },
                        border = BorderStroke(1.dp, GlassBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (stepIndex > 0) tr("السابق", "Back") else tr("تخطي", "Skip"),
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = {
                            if (stepIndex < tutorialSteps.lastIndex) {
                                stepIndex += 1
                            } else {
                                onDismiss()
                                onJumpToWorld()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = step.accent, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tutorial_next_button")
                    ) {
                        Text(
                            text = if (stepIndex < tutorialSteps.lastIndex) tr("التالي", "Next") else tr("ابدأ التدريب!", "Practice!"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
