package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

const val MAX_GOLD_BALANCE: Long = 999_999_999L
const val MAX_ENERGY_SHARDS: Long = 999_999L
const val MAX_STAT_VALUE: Int = 100
const val ARHMAN_CHARACTER_ID: String = "arhman_supreme"
const val STARTER_CHARACTER_ID: String = "goku_ui"
const val DIRECTOR_PRICE_LABEL: String = "100$"
const val DEVELOPER_NAME_AR: String = "عبدالرحمن قاسم مي عثمان"
const val DEVELOPER_NAME_EN: String = "Abdulrahman Khasim Mai Othman"
const val DEVELOPER_EMAIL: String = "arhmankhasim@gmail.com"
const val DEVELOPER_PHONE: String = "783144656"

enum class NavTab(val route: String, val labelAr: String, val labelEn: String) {
    HOME("home", "الرئيسية", "Home"),
    WORLD("world", "العالم", "World"),
    ARENA("arena", "القتال", "Arena"),
    ROSTER("roster", "الشخصيات", "Roster"),
    MISSIONS("missions", "المهمات", "Missions"),
    SKILLS("skills", "المهارات", "Skills")
}

enum class Faction(val labelAr: String) {
    SUPREME("قوة لا نهائية ∞"),
    HERO("بطل أنمي"),
    VILLAIN("شرير أنمي")
}

enum class ElementType(val labelAr: String, val colorHex: Long) {
    SOVEREIGN("الطاقة اللانهائية ∞", 0xFFFFD046),
    FLAME("الكي واللهب", 0xFFFF5722),
    LIGHTNING("السرعة والبرق", 0xFF00E5FF),
    GRAVITY("اللامحدود والجاذبية", 0xFFB388FF),
    TIME("الهاكي والزمن", 0xFF00E676),
    ICE("السيوف والقطع", 0xFF40C4FF),
    VOID("الفراغ واللعنات", 0xFFFF2E7E),
    VENOM("التدمير الكوني", 0xFFAEEA00)
}

enum class AuraColor(val id: String, val labelAr: String, val colorHex: Long) {
    GOLD("gold", "ذهبي لا نهائي", 0xFFFFD046),
    CYAN("cyan", "غريزة زرقاء", 0xFF00E5FF),
    CRIMSON("crimson", "قرمزي ناري", 0xFFFF2E7E),
    VIOLET("violet", "أرجواني فراغي", 0xFFB388FF),
    EMERALD("emerald", "زمردي هاكي", 0xFF00E676)
}

enum class TechniqueCategory(val labelAr: String) {
    STRIKE("هجوم سريع"),
    BURST("تقنية خارقة"),
    MOBILITY("تنقل فائق"),
    ULTIMATE("المجال المطلق")
}

enum class WeatherMode(val id: String, val labelAr: String) {
    CLEAR("clear", "صافي"),
    NEON_RAIN("rain", "مطر نيون"),
    ENERGY_STORM("storm", "عاصفة برق")
}

enum class TimeOfDay(val id: String, val labelAr: String) {
    SUNSET("sunset", "غروب النيون"),
    NIGHT("night", "ليل أنيما"),
    DAWN("dawn", "فجر ذهبي")
}

enum class DistrictId(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val accentHex: Long,
    val villainNameAr: String,
    val villainNameEn: String,
    val villainAccentHex: Long,
    val rescueMissionId: String
) {
    CENTRAL_NEON(
        id = "central_neon",
        nameAr = "عالم دراغون بول",
        nameEn = "Dragon World",
        subtitleAr = "سهول الكي الذهبية وسماء النيون حيث يتربص فريزا",
        accentHex = 0xFF00E5FF,
        villainNameAr = "فريزا",
        villainNameEn = "Frieza",
        villainAccentHex = 0xFFB388FF,
        rescueMissionId = "mission_1"
    ),
    SHADOW_TOWERS(
        id = "shadow_towers",
        nameAr = "عالم الشينوبي",
        nameEn = "Shinobi World",
        subtitleAr = "قرية الورق وأبراج الظلام تحت حكم مادارا أوتشيها",
        accentHex = 0xFFFF6D00,
        villainNameAr = "مادارا أوتشيها",
        villainNameEn = "Madara",
        villainAccentHex = 0xFFFF2E7E,
        rescueMissionId = "mission_2"
    ),
    CYBER_HARBOR(
        id = "cyber_harbor",
        nameAr = "عالم القراصنة",
        nameEn = "Grand Line",
        subtitleAr = "البحر الكبير وجزر العواصف حيث يزأر كايدو",
        accentHex = 0xFF00E676,
        villainNameAr = "كايدو",
        villainNameEn = "Kaido",
        villainAccentHex = 0xFFAEEA00,
        rescueMissionId = "mission_3"
    ),
    STORM_SANCTUARY(
        id = "storm_sanctuary",
        nameAr = "عالم الجوجوتسو",
        nameEn = "Jujutsu World",
        subtitleAr = "معبد شيبويا الملعون ومملكة الضريح الخبيث لسوكونا",
        accentHex = 0xFFFF2E7E,
        villainNameAr = "سوكونا",
        villainNameEn = "Sukuna",
        villainAccentHex = 0xFFFF1744,
        rescueMissionId = "mission_4"
    ),
    HERO_CITY_Z(
        id = "hero_city_z",
        nameAr = "عالم اللكمة الواحدة",
        nameEn = "Hero City Z",
        subtitleAr = "المدينة المدمرة Z وساحة تحدي غارو الكوني",
        accentHex = 0xFFB388FF,
        villainNameAr = "غارو الكوني",
        villainNameEn = "Cosmic Garou",
        villainAccentHex = 0xFF7C4DFF,
        rescueMissionId = "mission_5"
    ),
    CITADEL(
        id = "citadel",
        nameAr = "عالم السيادة اللانهائية",
        nameEn = "Infinite World",
        subtitleAr = "عرش الطاقة المطلقة لعبدالرحمن قاسم ضد اللورد بوروس",
        accentHex = 0xFFFFD046,
        villainNameAr = "اللورد بوروس",
        villainNameEn = "Lord Boros",
        villainAccentHex = 0xFFFFD046,
        rescueMissionId = "mission_6"
    )
}

data class TechniqueSpec(
    val id: String,
    val nameAr: String,
    val descAr: String,
    val category: TechniqueCategory,
    val element: ElementType,
    val power: Int,
    val energyCost: Int,
    val radiusScale: Float,
    val cooldownSec: Float
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val titleAr: String,
    val loreAr: String,
    val faction: String,
    val element: String,
    val isUnlocked: Boolean,
    val isPremium: Boolean,
    val priceLabel: String?,
    val rescueMissionId: String?,
    val attack: Int,
    val speed: Int,
    val energy: Int,
    val defense: Int,
    val domainPower: Int,
    val envControl: Int,
    val auraColorId: String,
    val slot1TechId: String,
    val slot2TechId: String,
    val slot3TechId: String,
    val slot4TechId: String,
    val sortOrder: Int
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val chapter: Int,
    val titleAr: String,
    val storyIntroAr: String,
    val objectiveAr: String,
    val districtId: String,
    val villainId: String,
    val rescueCharacterId: String,
    val rewardGold: Long,
    val rewardShards: Long,
    val recommendedPower: Int,
    val isCompleted: Boolean,
    val villainMaxHp: Int
)

@Entity(tableName = "player_state")
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val goldBalance: Long = 12_500L,
    val energyShards: Long = 180L,
    val activeCharacterId: String = STARTER_CHARACTER_ID,
    val activeDistrictId: String = DistrictId.CENTRAL_NEON.id,
    val directorModeUnlocked: Boolean = false,
    val directorModeEnabled: Boolean = false,
    val infiniteEnergy: Boolean = false,
    val lowGravity: Boolean = false,
    val weatherMode: String = WeatherMode.CLEAR.id,
    val timeOfDay: String = TimeOfDay.SUNSET.id,
    val wantedLevel: Int = 1,
    val totalDestroyedProps: Int = 0
)

fun CharacterEntity.hasInfinitePower(): Boolean = id == ARHMAN_CHARACTER_ID

object GameCatalog {

    val techniques: List<TechniqueSpec> = listOf(
        // Strike
        TechniqueSpec(
            id = "sovereign_slash",
            nameAr = "ضربة عبدالرحمن اللانهائية ∞",
            descAr = "هجمة ذهبية بقوة لا نهائية تمحو الحواجز والأعداء فوراً.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.SOVEREIGN,
            power = 999,
            energyCost = 0,
            radiusScale = 1.9f,
            cooldownSec = 0.25f
        ),
        TechniqueSpec(
            id = "kame_strike",
            nameAr = "وابل قبضات الغريزة",
            descAr = "سلسلة ضربات كي خاطفة بسرعة الغريزة الفائقة.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.LIGHTNING,
            power = 82,
            energyCost = 7,
            radiusScale = 1.15f,
            cooldownSec = 0.38f
        ),
        TechniqueSpec(
            id = "normal_punch",
            nameAr = "لكمة سايتاما العادية",
            descAr = "لكمة بسيطة المظهر لكنها تحطم الأبراج بضربة واحدة.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.FLAME,
            power = 115,
            energyCost = 5,
            radiusScale = 1.25f,
            cooldownSec = 0.42f
        ),
        TechniqueSpec(
            id = "rasengan_hit",
            nameAr = "راسينغان السريعة",
            descAr = "كرة تشاكرا دوارة تقذف الأشرار عبر شوارع النيون.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.LIGHTNING,
            power = 78,
            energyCost = 8,
            radiusScale = 1.1f,
            cooldownSec = 0.42f
        ),
        TechniqueSpec(
            id = "three_sword_cut",
            nameAr = "قطع السيوف الثلاثة",
            descAr = "هجمة سيوف هوائية خضراء تقطع المعادن والبلورات.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.ICE,
            power = 84,
            energyCost = 8,
            radiusScale = 1.2f,
            cooldownSec = 0.44f
        ),
        TechniqueSpec(
            id = "void_pierce",
            nameAr = "شعاع اللعنات",
            descAr = "تقطيع خفي يشل الخصم ويمزق دروع المدينة.",
            category = TechniqueCategory.STRIKE,
            element = ElementType.VOID,
            power = 86,
            energyCost = 9,
            radiusScale = 1.15f,
            cooldownSec = 0.45f
        ),
        // Burst
        TechniqueSpec(
            id = "celestial_collapse",
            nameAr = "انهيار الكون اللانهائي ∞",
            descAr = "يجمع طاقة الأكوان كلها ثم يطلقها بموجة لا نهائية.",
            category = TechniqueCategory.BURST,
            element = ElementType.SOVEREIGN,
            power = 999,
            energyCost = 0,
            radiusScale = 2.4f,
            cooldownSec = 0.9f
        ),
        TechniqueSpec(
            id = "kamehameha_wave",
            nameAr = "كاميهاميها الكونية",
            descAr = "شعاع كي أزرق عملاق يشق أنيما سيتي بالكامل.",
            category = TechniqueCategory.BURST,
            element = ElementType.LIGHTNING,
            power = 128,
            energyCost = 16,
            radiusScale = 1.75f,
            cooldownSec = 1.4f
        ),
        TechniqueSpec(
            id = "serious_punch",
            nameAr = "اللكمة الجادة",
            descAr = "موجة صدمية هائلة تشطر السحب وتفجر كل العوائق.",
            category = TechniqueCategory.BURST,
            element = ElementType.FLAME,
            power = 160,
            energyCost = 18,
            radiusScale = 2.0f,
            cooldownSec = 1.5f
        ),
        TechniqueSpec(
            id = "hollow_purple",
            nameAr = "الأرجواني المجوف",
            descAr = "دمج الجذب والدفع لمحو أي جسم في مسار الطاقة.",
            category = TechniqueCategory.BURST,
            element = ElementType.GRAVITY,
            power = 142,
            energyCost = 20,
            radiusScale = 1.85f,
            cooldownSec = 1.6f
        ),
        TechniqueSpec(
            id = "rasenshuriken",
            nameAr = "راسينشوريكن الباريون",
            descAr = "إعصار رياح وطاقة ذرية يضرب أهدافاً متعددة.",
            category = TechniqueCategory.BURST,
            element = ElementType.TIME,
            power = 122,
            energyCost = 18,
            radiusScale = 1.65f,
            cooldownSec = 1.5f
        ),
        TechniqueSpec(
            id = "death_beam",
            nameAr = "شعاع الإبادة الكوني",
            descAr = "حزمة ليزر قرمزية خارقة من طاقة فريزا السوداء.",
            category = TechniqueCategory.BURST,
            element = ElementType.VOID,
            power = 130,
            energyCost = 18,
            radiusScale = 1.6f,
            cooldownSec = 1.5f
        ),
        // Mobility (Replaces Cars!)
        TechniqueSpec(
            id = "omni_blink",
            nameAr = "الانتقال اللانهائي ∞",
            descAr = "عبور فوري لكل أرجاء العالم المفتوح بسرعة لا نهائية.",
            category = TechniqueCategory.MOBILITY,
            element = ElementType.SOVEREIGN,
            power = 220,
            energyCost = 0,
            radiusScale = 1.6f,
            cooldownSec = 0.35f
        ),
        TechniqueSpec(
            id = "instant_transmission",
            nameAr = "الانتقال الآني",
            descAr = "تقنية غوكو! بديل السيارات للتنقل الخاطف عبر الشوارع.",
            category = TechniqueCategory.MOBILITY,
            element = ElementType.LIGHTNING,
            power = 54,
            energyCost = 9,
            radiusScale = 1.1f,
            cooldownSec = 0.7f
        ),
        TechniqueSpec(
            id = "side_hops",
            nameAr = "القفزات الجادة الخارقة",
            descAr = "اندفاع سايتاما يخلّف موجات هوائية تحطم الأرض.",
            category = TechniqueCategory.MOBILITY,
            element = ElementType.FLAME,
            power = 65,
            energyCost = 8,
            radiusScale = 1.15f,
            cooldownSec = 0.75f
        ),
        TechniqueSpec(
            id = "gear5_bounce",
            nameAr = "وثبة الجير الخامس",
            descAr = "تحويل شوارع المدينة إلى مطاط والانطلاق نحو السماء.",
            category = TechniqueCategory.MOBILITY,
            element = ElementType.TIME,
            power = 56,
            energyCost = 10,
            radiusScale = 1.2f,
            cooldownSec = 0.8f
        ),
        // Ultimate Domain
        TechniqueSpec(
            id = "arhman_domain",
            nameAr = "مجال عبدالرحمن اللانهائي ∞",
            descAr = "قوة مطلقة لا نهائية تخضع المدينة كلها والخصوم لإرادته.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.SOVEREIGN,
            power = 999,
            energyCost = 0,
            radiusScale = 3.2f,
            cooldownSec = 2.0f
        ),
        TechniqueSpec(
            id = "ui_spirit_bomb",
            nameAr = "كرة الروح الفائقة",
            descAr = "قنبلة طاقة تجمع قوة أنيما سيتي بالكامل في ضربة ساحقة.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.LIGHTNING,
            power = 210,
            energyCost = 36,
            radiusScale = 2.4f,
            cooldownSec = 3.8f
        ),
        TechniqueSpec(
            id = "bajrang_gun",
            nameAr = "قبضة الباجرانغ العملاقة",
            descAr = "ضربة الجير الخامس الأسطورية المشحونة بهاكي الملكي.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.TIME,
            power = 215,
            energyCost = 38,
            radiusScale = 2.35f,
            cooldownSec = 3.9f
        ),
        TechniqueSpec(
            id = "infinite_void",
            nameAr = "تمدد المجال: الفراغ اللانهائي",
            descAr = "يجمد كل شيء داخل الساحة ويُنهك الزعماء بطاقة لا متناهية.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.GRAVITY,
            power = 225,
            energyCost = 40,
            radiusScale = 2.5f,
            cooldownSec = 4.0f
        ),
        TechniqueSpec(
            id = "tengai_shinsei",
            nameAr = "نيزك السوسانو المزدوج",
            descAr = "مادارا يسقط نيزكاً كونياً يهز أبراج الظلام.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.VENOM,
            power = 220,
            energyCost = 40,
            radiusScale = 2.45f,
            cooldownSec = 4.1f
        ),
        TechniqueSpec(
            id = "malevolent_shrine",
            nameAr = "الضريح الخبيث",
            descAr = "عاصفة تقطيع لانهائية من ملك اللعنات سوكونا.",
            category = TechniqueCategory.ULTIMATE,
            element = ElementType.VOID,
            power = 230,
            energyCost = 42,
            radiusScale = 2.5f,
            cooldownSec = 4.0f
        )
    )

    fun techniqueById(id: String): TechniqueSpec =
        techniques.firstOrNull { it.id == id } ?: techniques.first()

    fun techniquesForCategory(category: TechniqueCategory): List<TechniqueSpec> =
        techniques.filter { it.category == category }

    fun seedCharacters(): List<CharacterEntity> = listOf(
        CharacterEntity(
            id = ARHMAN_CHARACTER_ID,
            nameAr = "عبدالرحمن قاسم",
            titleAr = "السيادة المطلقة • قوة لا نهائية ∞",
            loreAr = "أقوى شخصية على الإطلاق في عالم GTA6 VERSION ANIME — قوته لا نهائية (∞) وطاقته لا تنفد أبداً. يمتلك مجال عبدالرحمن اللانهائي القادر على إخضاع كل أبطال وأشرار الأنمي وتدمير البيئة بلمسة واحدة.",
            faction = Faction.SUPREME.name,
            element = ElementType.SOVEREIGN.name,
            isUnlocked = false,
            isPremium = true,
            priceLabel = DIRECTOR_PRICE_LABEL,
            rescueMissionId = null,
            attack = 100,
            speed = 100,
            energy = 100,
            defense = 100,
            domainPower = 100,
            envControl = 100,
            auraColorId = AuraColor.GOLD.id,
            slot1TechId = "sovereign_slash",
            slot2TechId = "celestial_collapse",
            slot3TechId = "omni_blink",
            slot4TechId = "arhman_domain",
            sortOrder = 0
        ),
        CharacterEntity(
            id = STARTER_CHARACTER_ID,
            nameAr = "غوكو",
            titleAr = "الغريزة الفائقة • سايان",
            loreAr = "أسطورة القتال الأول! يستبدل السيارات بالانتقال الآني والأسلحة بشعاع الكاميهاميها الكونية لإنقاذ أبطال الأنمي داخل أنيما سيتي.",
            faction = Faction.HERO.name,
            element = ElementType.LIGHTNING.name,
            isUnlocked = true,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = null,
            attack = 88,
            speed = 86,
            energy = 90,
            defense = 80,
            domainPower = 85,
            envControl = 84,
            auraColorId = AuraColor.CYAN.id,
            slot1TechId = "kame_strike",
            slot2TechId = "kamehameha_wave",
            slot3TechId = "instant_transmission",
            slot4TechId = "ui_spirit_bomb",
            sortOrder = 1
        ),
        CharacterEntity(
            id = "saitama_opm",
            nameAr = "سايتاما",
            titleAr = "رجل اللكمة الواحدة",
            loreAr = "بطل لا يُقهر يملك لكمة جادة تشطر السحب والأبراج في لحظة. يُفتح عند إنقاذه في المهمة الأولى داخل حي النيون المركزي.",
            faction = Faction.HERO.name,
            element = ElementType.FLAME.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_1",
            attack = 98,
            speed = 92,
            energy = 85,
            defense = 96,
            domainPower = 90,
            envControl = 95,
            auraColorId = AuraColor.GOLD.id,
            slot1TechId = "normal_punch",
            slot2TechId = "serious_punch",
            slot3TechId = "side_hops",
            slot4TechId = "ui_spirit_bomb",
            sortOrder = 2
        ),
        CharacterEntity(
            id = "naruto_baryon",
            nameAr = "ناروتو أوزوماكي",
            titleAr = "الهوكاغي السابع • الباريون",
            loreAr = "يحشد طاقة الكوراما والباريون لتفجير عصابات الأشرار بالراسينغان والراسينشوريكن في شوارع أنيما سيتي.",
            faction = Faction.HERO.name,
            element = ElementType.TIME.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_2",
            attack = 85,
            speed = 89,
            energy = 94,
            defense = 82,
            domainPower = 86,
            envControl = 83,
            auraColorId = AuraColor.CRIMSON.id,
            slot1TechId = "rasengan_hit",
            slot2TechId = "rasenshuriken",
            slot3TechId = "instant_transmission",
            slot4TechId = "bajrang_gun",
            sortOrder = 3
        ),
        CharacterEntity(
            id = "luffy_g5",
            nameAr = "لوفي",
            titleAr = "الجير الخامس • قبعة القش",
            loreAr = "يحوّل المباني والطرقات إلى مطاط بضحكته الأسطورية ويسحق الأعداء بقبضة الباجرانغ المشحونة بالهاكي الملكي.",
            faction = Faction.HERO.name,
            element = ElementType.TIME.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_3",
            attack = 87,
            speed = 88,
            energy = 86,
            defense = 88,
            domainPower = 87,
            envControl = 92,
            auraColorId = AuraColor.EMERALD.id,
            slot1TechId = "normal_punch",
            slot2TechId = "rasenshuriken",
            slot3TechId = "gear5_bounce",
            slot4TechId = "bajrang_gun",
            sortOrder = 4
        ),
        CharacterEntity(
            id = "gojo_limitless",
            nameAr = "غوجو ساتورو",
            titleAr = "الأقوى في عالم الجوجوتسو",
            loreAr = "يسيطر على الفضاء بالتقنية اللامحدودة والأرجواني المجوف، ويشلّ الزعماء داخل مجال الفراغ اللانهائي.",
            faction = Faction.HERO.name,
            element = ElementType.GRAVITY.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_4",
            attack = 92,
            speed = 93,
            energy = 95,
            defense = 94,
            domainPower = 96,
            envControl = 90,
            auraColorId = AuraColor.VIOLET.id,
            slot1TechId = "void_pierce",
            slot2TechId = "hollow_purple",
            slot3TechId = "instant_transmission",
            slot4TechId = "infinite_void",
            sortOrder = 5
        ),
        CharacterEntity(
            id = "zoro_enma",
            nameAr = "رورونوا زورو",
            titleAr = "سيد السيوف الثلاثة",
            loreAr = "سياف لا يتراجع، يشق الأبراج النيونية بضربات الهاكي الخضراء وسيف إنما القاطع.",
            faction = Faction.HERO.name,
            element = ElementType.ICE.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_5",
            attack = 89,
            speed = 82,
            energy = 80,
            defense = 84,
            domainPower = 82,
            envControl = 86,
            auraColorId = AuraColor.EMERALD.id,
            slot1TechId = "three_sword_cut",
            slot2TechId = "hollow_purple",
            slot3TechId = "side_hops",
            slot4TechId = "tengai_shinsei",
            sortOrder = 6
        ),
        CharacterEntity(
            id = "frieza_black",
            nameAr = "فريزا",
            titleAr = "الإمبراطور الكوني • بلاك فريزا",
            loreAr = "عدو غوكو اللدود الذي يستعمر حي النيون المركزي بشعاع الإبادة القرمزي ويحتجز الأبطال داخل أقفاص طاقية.",
            faction = Faction.VILLAIN.name,
            element = ElementType.VOID.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_6",
            attack = 90,
            speed = 88,
            energy = 90,
            defense = 83,
            domainPower = 89,
            envControl = 87,
            auraColorId = AuraColor.VIOLET.id,
            slot1TechId = "void_pierce",
            slot2TechId = "death_beam",
            slot3TechId = "instant_transmission",
            slot4TechId = "tengai_shinsei",
            sortOrder = 7
        ),
        CharacterEntity(
            id = "madara_uchiha",
            nameAr = "مادارا أوتشيها",
            titleAr = "شبح الأوتشيها • السوسانو",
            loreAr = "أسقط النيازك فوق أبراج الظلام ويسعى للسيطرة على عالم GTA6 VERSION ANIME بالكامل.",
            faction = Faction.VILLAIN.name,
            element = ElementType.VENOM.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_7",
            attack = 91,
            speed = 84,
            energy = 92,
            defense = 89,
            domainPower = 93,
            envControl = 91,
            auraColorId = AuraColor.CRIMSON.id,
            slot1TechId = "three_sword_cut",
            slot2TechId = "death_beam",
            slot3TechId = "gear5_bounce",
            slot4TechId = "tengai_shinsei",
            sortOrder = 8
        ),
        CharacterEntity(
            id = "sukuna_king",
            nameAr = "سوكونا",
            titleAr = "ملك اللعنات المطلق",
            loreAr = "الزعيم الأخير في قلعة السيادة، يمزق المدينة بضريحه الخبيث ولا يستطيع إيقافه إلا أساطير الأنمي أو عبدالرحمن قاسم.",
            faction = Faction.VILLAIN.name,
            element = ElementType.VOID.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_8",
            attack = 94,
            speed = 88,
            energy = 93,
            defense = 88,
            domainPower = 95,
            envControl = 92,
            auraColorId = AuraColor.CRIMSON.id,
            slot1TechId = "void_pierce",
            slot2TechId = "hollow_purple",
            slot3TechId = "instant_transmission",
            slot4TechId = "malevolent_shrine",
            sortOrder = 9
        ),
        CharacterEntity(
            id = "kaido_beast",
            nameAr = "كايدو",
            titleAr = "ملك الوحوش • إمبراطور البحر",
            loreAr = "تنين البحر الكبير الذي يحكم عالم القراصنة بصاعقة الباغوا ولهب التنين.",
            faction = Faction.VILLAIN.name,
            element = ElementType.VENOM.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_9",
            attack = 93,
            speed = 80,
            energy = 91,
            defense = 95,
            domainPower = 90,
            envControl = 92,
            auraColorId = AuraColor.EMERALD.id,
            slot1TechId = "normal_punch",
            slot2TechId = "serious_punch",
            slot3TechId = "gear5_bounce",
            slot4TechId = "tengai_shinsei",
            sortOrder = 10
        ),
        CharacterEntity(
            id = "garou_cosmic",
            nameAr = "غارو الكوني",
            titleAr = "صياد الأبطال • الوضع الكوني",
            loreAr = "وحش الفنون القتالية الذي ينسخ تقنيات خصومه ويهدد المدينة Z بالطاقة النجمية.",
            faction = Faction.VILLAIN.name,
            element = ElementType.GRAVITY.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_10",
            attack = 95,
            speed = 94,
            energy = 92,
            defense = 90,
            domainPower = 94,
            envControl = 91,
            auraColorId = AuraColor.VIOLET.id,
            slot1TechId = "kame_strike",
            slot2TechId = "hollow_purple",
            slot3TechId = "instant_transmission",
            slot4TechId = "infinite_void",
            sortOrder = 11
        ),
        CharacterEntity(
            id = "lord_boros",
            nameAr = "اللورد بوروس",
            titleAr = "مهيمن الكون • قلعة السيادة",
            loreAr = "زعيم غزاة الكون في عالم السيادة اللانهائية، يبحث عن خصم لا يُقهر أمام عبدالرحمن قاسم.",
            faction = Faction.VILLAIN.name,
            element = ElementType.SOVEREIGN.name,
            isUnlocked = false,
            isPremium = false,
            priceLabel = null,
            rescueMissionId = "mission_6",
            attack = 96,
            speed = 93,
            energy = 95,
            defense = 91,
            domainPower = 95,
            envControl = 94,
            auraColorId = AuraColor.GOLD.id,
            slot1TechId = "normal_punch",
            slot2TechId = "death_beam",
            slot3TechId = "side_hops",
            slot4TechId = "ui_spirit_bomb",
            sortOrder = 12
        )
    )

    fun seedMissions(): List<MissionEntity> = listOf(
        MissionEntity(
            id = "mission_1",
            chapter = 1,
            titleAr = "عالم دراغون بول: إنقاذ سايتاما",
            storyIntroAr = "نصب فريزا فخاً طاقياً فوق سهول الكي في عالم دراغون بول. اهزم فريزا وحرر سايتاما الآن!",
            objectiveAr = "اهزم فريزا وحرر سايتاما",
            districtId = DistrictId.CENTRAL_NEON.id,
            villainId = "frieza_black",
            rescueCharacterId = "saitama_opm",
            rewardGold = 30_000L,
            rewardShards = 150L,
            recommendedPower = 65,
            isCompleted = false,
            villainMaxHp = 340
        ),
        MissionEntity(
            id = "mission_2",
            chapter = 2,
            titleAr = "عالم الشينوبي: إنقاذ ناروتو",
            storyIntroAr = "استولى مادارا أوتشيها على قرية الورق ويحتجز ناروتو أوزوماكي داخل درع السوسانو. حطمه وأنقذه!",
            objectiveAr = "اهزم مادارا وحرر ناروتو",
            districtId = DistrictId.SHADOW_TOWERS.id,
            villainId = "madara_uchiha",
            rescueCharacterId = "naruto_baryon",
            rewardGold = 50_000L,
            rewardShards = 240L,
            recommendedPower = 72,
            isCompleted = false,
            villainMaxHp = 460
        ),
        MissionEntity(
            id = "mission_3",
            chapter = 3,
            titleAr = "عالم القراصنة: إنقاذ لوفي",
            storyIntroAr = "فوق أمواج البحر الكبير، يحاصر كايدو ملك الوحوش لوفي. اسقط كايدو وافتح الجير الخامس!",
            objectiveAr = "اهزم كايدو وحرر لوفي",
            districtId = DistrictId.CYBER_HARBOR.id,
            villainId = "kaido_beast",
            rescueCharacterId = "luffy_g5",
            rewardGold = 75_000L,
            rewardShards = 350L,
            recommendedPower = 78,
            isCompleted = false,
            villainMaxHp = 540
        ),
        MissionEntity(
            id = "mission_4",
            chapter = 4,
            titleAr = "عالم الجوجوتسو: إنقاذ غوجو",
            storyIntroAr = "تشتعل مواجهة اللعنات في معبد شيبويا الملعون! اهزم سوكونا لفك الختم عن غوجو ساتورو.",
            objectiveAr = "اهزم سوكونا وحرر غوجو ساتورو",
            districtId = DistrictId.STORM_SANCTUARY.id,
            villainId = "sukuna_king",
            rescueCharacterId = "gojo_limitless",
            rewardGold = 100_000L,
            rewardShards = 500L,
            recommendedPower = 84,
            isCompleted = false,
            villainMaxHp = 620
        ),
        MissionEntity(
            id = "mission_5",
            chapter = 5,
            titleAr = "عالم اللكمة الواحدة: إنقاذ زورو",
            storyIntroAr = "في المدينة Z المدمرة، يتحدى غارو الكوني السياف رورونوا زورو. اهزم غارو وأنقذ زورو!",
            objectiveAr = "اهزم غارو الكوني وحرر زورو",
            districtId = DistrictId.HERO_CITY_Z.id,
            villainId = "garou_cosmic",
            rescueCharacterId = "zoro_enma",
            rewardGold = 120_000L,
            rewardShards = 600L,
            recommendedPower = 87,
            isCompleted = false,
            villainMaxHp = 680
        ),
        MissionEntity(
            id = "mission_6",
            chapter = 6,
            titleAr = "عالم السيادة اللانهائية: اللورد بوروس",
            storyIntroAr = "فوق عرش الطاقة المطلقة في قلعة عبدالرحمن قاسم، يتجرأ اللورد بوروس على تحديك. اهزمه وافتحه للعب!",
            objectiveAr = "اهزم اللورد بوروس وحرر القلعة",
            districtId = DistrictId.CITADEL.id,
            villainId = "lord_boros",
            rescueCharacterId = "lord_boros",
            rewardGold = 180_000L,
            rewardShards = 900L,
            recommendedPower = 92,
            isCompleted = false,
            villainMaxHp = 820
        ),
        MissionEntity(
            id = "mission_7",
            chapter = 7,
            titleAr = "تجنيد فريزا (عالم دراغون بول)",
            storyIntroAr = "ارجع إلى عالم دراغون بول وواجه فريزا الأسود لضمّه إلى مقاتليك.",
            objectiveAr = "اهزم فريزا وافتحه للعب",
            districtId = DistrictId.CENTRAL_NEON.id,
            villainId = "frieza_black",
            rescueCharacterId = "frieza_black",
            rewardGold = 140_000L,
            rewardShards = 700L,
            recommendedPower = 88,
            isCompleted = false,
            villainMaxHp = 700
        ),
        MissionEntity(
            id = "mission_8",
            chapter = 8,
            titleAr = "تجنيد مادارا (عالم الشينوبي)",
            storyIntroAr = "اكسر السوسانو في عالم الشينوبي لتفتح مادارا أوتشيها للعب.",
            objectiveAr = "اهزم مادارا وافتحه للعب",
            districtId = DistrictId.SHADOW_TOWERS.id,
            villainId = "madara_uchiha",
            rescueCharacterId = "madara_uchiha",
            rewardGold = 160_000L,
            rewardShards = 780L,
            recommendedPower = 90,
            isCompleted = false,
            villainMaxHp = 740
        ),
        MissionEntity(
            id = "mission_9",
            chapter = 9,
            titleAr = "تجنيد كايدو (عالم القراصنة)",
            storyIntroAr = "أسقط إمبراطور البحر كايدو في عالم القراصنة لتضمّ قوته إلى فريقك.",
            objectiveAr = "اهزم كايدو وافتحه للعب",
            districtId = DistrictId.CYBER_HARBOR.id,
            villainId = "kaido_beast",
            rescueCharacterId = "kaido_beast",
            rewardGold = 190_000L,
            rewardShards = 920L,
            recommendedPower = 92,
            isCompleted = false,
            villainMaxHp = 780
        ),
        MissionEntity(
            id = "mission_10",
            chapter = 10,
            titleAr = "تجنيد سوكونا وغارو (النهائي)",
            storyIntroAr = "تغلّب على غارو الكوني وملك اللعنات لتفتح كامل أشرار عوالم الأنمي.",
            objectiveAr = "اهزم سوكونا وافتحه للعب",
            districtId = DistrictId.STORM_SANCTUARY.id,
            villainId = "sukuna_king",
            rescueCharacterId = "sukuna_king",
            rewardGold = 260_000L,
            rewardShards = 1300L,
            recommendedPower = 95,
            isCompleted = false,
            villainMaxHp = 880
        )
    )
}
