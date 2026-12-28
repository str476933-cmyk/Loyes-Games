package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.random.Random

private data class TriviaQ(val q: String, val options: List<String>, val answerIndex: Int)

private val triviaBank = listOf(
    TriviaQ("ما هو أكبر كوكب في المجموعة الشمسية؟", listOf("المشتري", "زحل", "الأرض", "المريخ"), 0),
    TriviaQ("كم عدد قارات العالم؟", listOf("5", "6", "7", "8"), 2),
    TriviaQ("ما هو أسرع حيوان بري؟", listOf("الأسد", "الفهد", "الذئب", "الغزال"), 1),
    TriviaQ("أي عنصر رمزه الكيميائي O؟", listOf("الذهب", "الحديد", "الأكسجين", "الفضة"), 2),
    TriviaQ("ما هي عاصمة اليابان؟", listOf("بكين", "طوكيو", "سيول", "بانكوك"), 1),
    TriviaQ("كم عدد أيام السنة الكبيسة؟", listOf("364", "365", "366", "367"), 2),
    TriviaQ("ما هو أطول نهر في العالم غالباً؟", listOf("النيل", "الدجلة", "الفرات", "الدانوب"), 0),
    TriviaQ("كم عدد ألوان قوس قزح؟", listOf("5", "6", "7", "9"), 2),
    TriviaQ("أي كوكب يُعرف بالكوكب الأحمر؟", listOf("عطارد", "الزهرة", "المريخ", "أورانوس"), 2),
    TriviaQ("ما هو أصلب معدن طبيعي؟", listOf("الألماس", "الحديد", "الذهب", "النحاس"), 0),
    TriviaQ("ما هي وحدة قياس شدة التيار الكهربائي؟", listOf("الفولت", "الأمبير", "الأوم", "الواط"), 1),
    TriviaQ("من هو مخترع الهاتف؟", listOf("غراهام بيل", "نيوتن", "أينشتاين", "أديسون"), 0),
    TriviaQ("كم عدد أسنان الإنسان البالغ؟", listOf("28", "30", "32", "36"), 2),
    TriviaQ("ما هي أكبر محيطات الأرض؟", listOf("الأطلسي", "الهندي", "الهادئ", "المتجمد"), 2),
    TriviaQ("في أي مدينة يوجد برج خليفة؟", listOf("دبي", "الرياض", "الدوحة", "القاهرة"), 0),
    TriviaQ("ما هو الغاز الأكثر وفرة في الغلاف الجوي؟", listOf("الأكسجين", "النيتروجين", "الهيدروجين", "الهيليوم"), 1),
    TriviaQ("كم عدد حروف اللغة العربية؟", listOf("26", "27", "28", "29"), 2),
    TriviaQ("ما اسم أول قمر صناعي أُطلق للفضاء؟", listOf("سبوتنيك 1", "أبولو 11", "فوياجر", "هابل"), 0),
    TriviaQ("أي حيوان لا يستطيع القفز؟", listOf("الفيل", "الأرنب", "الكنغر", "القط"), 0),
    TriviaQ("كم عدد اللاعبين في فريق كرة القدم داخل الملعب؟", listOf("9", "10", "11", "12"), 2),
    TriviaQ("ما هو أصغر كوكب في المجموعة الشمسية؟", listOf("عطارد", "الزهرة", "نبتون", "المريخ"), 0),
    TriviaQ("كم عدد أضلاع الشكل السداسي؟", listOf("5", "6", "7", "8"), 1),
    TriviaQ("ما هو العضو المسؤول عن ضخ الدم في الجسم؟", listOf("الرئة", "الكبد", "القلب", "المعدة"), 2),
    TriviaQ("ما هي عملة المملكة العربية السعودية؟", listOf("الدرهم", "الريال", "الدينار", "الجنيه"), 1),
    TriviaQ("ما هي عاصمة الأردن؟", listOf("عمّان", "بيروت", "دمشق", "تونس"), 0),
    TriviaQ("أي طائر يُضرب به المثل في الذاكرة والسرعة ويبني عشه من الطين؟", listOf("الصقر", "الخطاف", "البومة", "النعامة"), 1),
    TriviaQ("ما هي نتيجة 12 × 12؟", listOf("124", "132", "144", "156"), 2),
    TriviaQ("أي كوكب يشتهر بحلقاته الجميلة الواضحة؟", listOf("زحل", "عطارد", "الزهرة", "الأرض"), 0),
    TriviaQ("ما هو الحيوان الملقب بسفينة الصحراء؟", listOf("الحصان", "الجمل", "الغزال", "النمر"), 1),
    TriviaQ("كم دقيقة في ساعتين ونصف؟", listOf("120", "140", "150", "160"), 2)
)

@Composable
fun TriviaQuizGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val questions = remember(game.id, resetToken) {
        triviaBank.shuffled(Random(game.seed + resetToken)).take(8)
    }
    var idx by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var correctCount by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var selected by remember(game.id, resetToken) { mutableIntStateOf(-1) }
    var finished by remember(game.id, resetToken) { mutableStateOf(false) }

    val q = questions[idx]

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LinearProgressIndicator(
            progress = { (idx + 1) / questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
            color = NeonEmerald,
            trackColor = SurfaceDark
        )
        Text(
            text = "السؤال ${idx + 1} من ${questions.size}",
            style = MaterialTheme.typography.titleMedium,
            color = NeonGold
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (finished) "أكملت الجولة!\nأجبت بشكل صحيح على $correctCount من ${questions.size}" else q.q,
                style = MaterialTheme.typography.headlineSmall,
                color = if (finished) NeonEmerald else Color.White
            )
        }

        if (!finished) {
            q.options.forEachIndexed { oIdx, opt ->
                val bg = when {
                    selected == -1 -> SurfaceElevated
                    oIdx == q.answerIndex -> NeonEmerald.copy(alpha = 0.35f)
                    oIdx == selected -> NeonCoral.copy(alpha = 0.35f)
                    else -> SurfaceDark
                }
                Button(
                    onClick = {
                        if (selected != -1) return@Button
                        selected = oIdx
                        if (oIdx == q.answerIndex) {
                            correctCount++
                            score += 25
                            onScoreChange(score)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White)
                ) {
                    Text(opt, style = MaterialTheme.typography.titleMedium)
                }
            }

            if (selected != -1) {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        if (idx + 1 < questions.size) {
                            idx++
                            selected = -1
                        } else {
                            finished = true
                            val stars = when {
                                correctCount >= 7 -> 3
                                correctCount >= 4 -> 2
                                correctCount >= 2 -> 1
                                else -> 0
                            }
                            onGameFinished(score, stars)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color(0xFF090C1B))
                ) {
                    Text(if (idx + 1 < questions.size) "السؤال التالي" else "عرض النتيجة النهائية", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
