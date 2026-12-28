package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.ui.theme.NeonViolet

enum class GameCategory(
    val titleAr: String,
    val subtitleAr: String,
    val accent: Color
) {
    ACTION("أكشن وسرعة", "تحديات حماسية وردود فعل فورية", NeonCoral),
    BRAIN("ذكاء وألغاز", "ألغاز منطقية وتركيز عميق", NeonCyan),
    MATH("رياضيات وتركيز", "حساب سريع واختبارات انتباه", NeonGold),
    CLASSIC("كلاسيكية ولوحية", "ألعاب الطاولة والاستراتيجية", NeonViolet),
    REACTION("إيقاع وتفاعل", "اختبار الذاكرة والسرعة بالمللي ثانية", NeonPink),
    TRIVIA("ثقافة وكلمات", "أسئلة ذكاء ومعلومات عامة بدون نت", NeonEmerald),
    LOCAL_2P("لاعبان - نفس الهاتف", "مبارزات حماسية مع صديقك جنباً إلى جنب", NeonSky)
}

enum class GameEngine(val labelAr: String) {
    SNAKE("ثعبان النيون"),
    GAME_2048("دمج 2048"),
    STAR_CATCHER("صائد النجوم"),
    METEOR_DODGE("سباق النيازك"),
    MEMORY_MATCH("ذاكرة النجوم"),
    SLIDING_PUZZLE("ترتيب الأرقام"),
    LIGHTS_OUT("إطفاء الأنوار"),
    SPEED_MATH("حساب البرق"),
    COLOR_STROOP("فخ الألوان"),
    TIC_TAC_TOE("إكس أو"),
    CONNECT_FOUR("أربعة في صف"),
    CODE_BREAKER("كسر الشفرة"),
    SIMON_PATTERN("متاهة الإيقاع"),
    TRIVIA_QUIZ("مسابقة الذكاء"),
    REACTION_DUEL("وميض التفاعل"),
    TAP_DUEL("حرب النقر")
}

enum class GameDifficulty(val labelAr: String, val color: Color) {
    EASY("سهل", NeonEmerald),
    MEDIUM("متوسط", NeonGold),
    HARD("صعب", NeonCoral),
    LEGEND("أسطوري", NeonPink)
}

data class GameItem(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val category: GameCategory,
    val engine: GameEngine,
    val difficulty: GameDifficulty,
    val seed: Int,
    val gridSize: Int = 4,
    val speedLevel: Int = 1,
    val targetValue: Int = 100,
    val twoPlayer: Boolean = false
)

enum class AppTab(val labelAr: String) {
    HOME("الرئيسية"),
    LIBRARY("الألعاب +1000"),
    LOCAL_2P("نفس الهاتف"),
    ONLINE("أون لاين"),
    PROFILE("حسابي")
}
