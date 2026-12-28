package com.example.data

object GameCatalog {

    private val spaceThemes = listOf(
        "المجرة", "البلازما", "الليزر", "النجم القطبي", "المذنب", "السديم",
        "الأفق", "الشهاب", "النيزك", "الكواكب", "المريخ", "زحل", "الشفق", "الوميض", "النبض"
    )

    private val puzzleThemes = listOf(
        "البلورة", "المكعب", "الساعة", "الظل", "الذهب", "الزمرد",
        "الفارس", "المفتاح", "القلعة", "البوصلة", "الدرع", "السيف", "البرج", "الهرم", "المتاهة"
    )

    private val triviaThemes = listOf(
        "جولة العلوم", "جولة الجغرافيا", "جولة التاريخ", "جولة الرياضة",
        "جولة الفضاء", "جولة التقنية", "جولة الألغاز", "جولة العباقرة", "جولة الطبيعة", "جولة التحدي"
    )

    private fun difficultyFor(index: Int, total: Int): GameDifficulty {
        val ratio = index.toFloat() / total.coerceAtLeast(1)
        return when {
            ratio < 0.3f -> GameDifficulty.EASY
            ratio < 0.6f -> GameDifficulty.MEDIUM
            ratio < 0.85f -> GameDifficulty.HARD
            else -> GameDifficulty.LEGEND
        }
    }

    /**
     * Generates 1,080 unique, deterministic, genuinely playable offline games across
     * 7 categories and 16 distinct interactive game engines.
     */
    val allGames: List<GameItem> by lazy {
        buildList(1100) {
            var num = 1

            // 1. ACTION: Snake (80)
            for (i in 0 until 80) {
                val diff = difficultyFor(i, 80)
                val theme = spaceThemes[i % spaceThemes.size]
                val wrap = i % 3 == 0
                add(
                    GameItem(
                        id = "snake_$i",
                        number = num++,
                        title = "ثعبان $theme #${i + 1}",
                        description = if (wrap) "حواف مفتوحة ومكافآت ذهبية متسارعة" else "متاهة حواجز نيون تتحدى سرعتك",
                        category = GameCategory.ACTION,
                        engine = GameEngine.SNAKE,
                        difficulty = diff,
                        seed = 1000 + i,
                        gridSize = if (i % 2 == 0) 14 else 16,
                        speedLevel = 1 + (i % 5),
                        targetValue = 80 + (i % 10) * 20
                    )
                )
            }

            // 2. ACTION: Star Catcher (80)
            for (i in 0 until 80) {
                val diff = difficultyFor(i, 80)
                val theme = spaceThemes[(i + 4) % spaceThemes.size]
                add(
                    GameItem(
                        id = "stars_$i",
                        number = num++,
                        title = "صائد $theme #${i + 1}",
                        description = "التقط النجوم المضيئة وتجنب القنابل الحمراء",
                        category = GameCategory.ACTION,
                        engine = GameEngine.STAR_CATCHER,
                        difficulty = diff,
                        seed = 2000 + i,
                        speedLevel = 1 + (i % 5),
                        targetValue = 150 + (i % 8) * 35
                    )
                )
            }

            // 3. ACTION: Meteor Dodge (70)
            for (i in 0 until 70) {
                val diff = difficultyFor(i, 70)
                val theme = spaceThemes[(i + 8) % spaceThemes.size]
                add(
                    GameItem(
                        id = "meteor_$i",
                        number = num++,
                        title = "سباق $theme #${i + 1}",
                        description = "تفادَ النيازك عبر المسارات واجمع دروع الطاقة",
                        category = GameCategory.ACTION,
                        engine = GameEngine.METEOR_DODGE,
                        difficulty = diff,
                        seed = 3000 + i,
                        gridSize = if (i % 3 == 0) 4 else 3,
                        speedLevel = 1 + (i % 5),
                        targetValue = 120 + (i % 9) * 30
                    )
                )
            }

            // 4. BRAIN: 2048 Merge (75)
            for (i in 0 until 75) {
                val diff = difficultyFor(i, 75)
                val theme = puzzleThemes[i % puzzleThemes.size]
                val grid = when {
                    i % 5 == 0 -> 3
                    i % 4 == 0 -> 5
                    else -> 4
                }
                val target = when {
                    grid == 3 -> 128
                    diff == GameDifficulty.EASY -> 256
                    diff == GameDifficulty.MEDIUM -> 512
                    diff == GameDifficulty.HARD -> 1024
                    else -> 2048
                }
                add(
                    GameItem(
                        id = "g2048_$i",
                        number = num++,
                        title = "دمج $theme $target #${i + 1}",
                        description = "لوحة ${grid}×${grid} — ادمج الأرقام للوصول إلى $target",
                        category = GameCategory.BRAIN,
                        engine = GameEngine.GAME_2048,
                        difficulty = diff,
                        seed = 4000 + i,
                        gridSize = grid,
                        targetValue = target
                    )
                )
            }

            // 5. BRAIN: Memory Match (80)
            for (i in 0 until 80) {
                val diff = difficultyFor(i, 80)
                val theme = puzzleThemes[(i + 3) % puzzleThemes.size]
                val grid = if (diff == GameDifficulty.EASY) 4 else if (i % 2 == 0) 4 else 6
                add(
                    GameItem(
                        id = "memory_$i",
                        number = num++,
                        title = "ذاكرة $theme #${i + 1}",
                        description = "اعثر على الأزواج المتشابهة بأقل عدد من المحاولات",
                        category = GameCategory.BRAIN,
                        engine = GameEngine.MEMORY_MATCH,
                        difficulty = diff,
                        seed = 5000 + i,
                        gridSize = if (grid == 6) 4 else 4,
                        speedLevel = 1 + (i % 4),
                        targetValue = 160 + (i % 6) * 40
                    )
                )
            }

            // 6. BRAIN: Sliding Puzzle (80)
            for (i in 0 until 80) {
                val diff = difficultyFor(i, 80)
                val theme = puzzleThemes[(i + 6) % puzzleThemes.size]
                val grid = when {
                    diff == GameDifficulty.EASY -> 3
                    diff == GameDifficulty.LEGEND && i % 3 == 0 -> 5
                    else -> 4
                }
                add(
                    GameItem(
                        id = "slide_$i",
                        number = num++,
                        title = "ترتيب $theme #${i + 1}",
                        description = "رتّب مربعات ${grid}×${grid} تصاعدياً بذكاء وسرعة",
                        category = GameCategory.BRAIN,
                        engine = GameEngine.SLIDING_PUZZLE,
                        difficulty = diff,
                        seed = 6000 + i,
                        gridSize = grid,
                        speedLevel = 12 + (i % 28),
                        targetValue = 200
                    )
                )
            }

            // 7. BRAIN: Lights Out (75)
            for (i in 0 until 75) {
                val diff = difficultyFor(i, 75)
                val theme = puzzleThemes[(i + 9) % puzzleThemes.size]
                val grid = if (diff == GameDifficulty.EASY) 3 else if (diff == GameDifficulty.LEGEND) 5 else 4
                add(
                    GameItem(
                        id = "lights_$i",
                        number = num++,
                        title = "أنوار $theme #${i + 1}",
                        description = "أطفئ جميع الأضواء على لوحة ${grid}×${grid} بالتبديل الذكي",
                        category = GameCategory.BRAIN,
                        engine = GameEngine.LIGHTS_OUT,
                        difficulty = diff,
                        seed = 7000 + i,
                        gridSize = grid,
                        speedLevel = 2 + (i % 6),
                        targetValue = 180
                    )
                )
            }

            // 8. MATH: Speed Math (80)
            val mathOps = listOf("الجمع", "الطرح", "الضرب", "المختلط")
            for (i in 0 until 80) {
                val diff = difficultyFor(i, 80)
                val op = mathOps[i % mathOps.size]
                add(
                    GameItem(
                        id = "math_$i",
                        number = num++,
                        title = "تحدي $op #${i + 1}",
                        description = "أجب بأسرع وقت قبل نفاد العداد لتحصد النقاط المضاعفة",
                        category = GameCategory.MATH,
                        engine = GameEngine.SPEED_MATH,
                        difficulty = diff,
                        seed = 8000 + i,
                        speedLevel = 1 + (i % 4), // op mode
                        targetValue = 10 + (i % 6) * 2
                    )
                )
            }

            // 9. MATH: Color Stroop (70)
            for (i in 0 until 70) {
                val diff = difficultyFor(i, 70)
                val theme = spaceThemes[(i + 2) % spaceThemes.size]
                add(
                    GameItem(
                        id = "stroop_$i",
                        number = num++,
                        title = "فخ ألوان $theme #${i + 1}",
                        description = "اختر لون الخط الحقيقي وليس معنى الكلمة المكتوبة!",
                        category = GameCategory.MATH,
                        engine = GameEngine.COLOR_STROOP,
                        difficulty = diff,
                        seed = 9000 + i,
                        speedLevel = 1 + (i % 5),
                        targetValue = 12 + (i % 5) * 3
                    )
                )
            }

            // 10. CLASSIC: Tic-Tac-Toe AI (55)
            for (i in 0 until 55) {
                val diff = difficultyFor(i, 55)
                val theme = puzzleThemes[(i + 1) % puzzleThemes.size]
                val grid = if (i % 4 == 0) 4 else 3
                add(
                    GameItem(
                        id = "ttt_ai_$i",
                        number = num++,
                        title = "إكس أو $theme #${i + 1}",
                        description = "واجه الذكاء الاصطناعي على لوحة ${grid}×${grid}",
                        category = GameCategory.CLASSIC,
                        engine = GameEngine.TIC_TAC_TOE,
                        difficulty = diff,
                        seed = 10000 + i,
                        gridSize = grid,
                        speedLevel = when (diff) {
                            GameDifficulty.EASY -> 1
                            GameDifficulty.MEDIUM -> 2
                            else -> 3
                        },
                        targetValue = 100,
                        twoPlayer = false
                    )
                )
            }

            // 11. CLASSIC: Connect Four AI (50)
            for (i in 0 until 50) {
                val diff = difficultyFor(i, 50)
                val theme = puzzleThemes[(i + 5) % puzzleThemes.size]
                add(
                    GameItem(
                        id = "c4_ai_$i",
                        number = num++,
                        title = "أربعة في صف $theme #${i + 1}",
                        description = "كوّن 4 قطع متتالية قبل الخصم الآلي",
                        category = GameCategory.CLASSIC,
                        engine = GameEngine.CONNECT_FOUR,
                        difficulty = diff,
                        seed = 11000 + i,
                        gridSize = 7,
                        speedLevel = if (diff == GameDifficulty.EASY) 1 else if (diff == GameDifficulty.MEDIUM) 2 else 3,
                        targetValue = 150,
                        twoPlayer = false
                    )
                )
            }

            // 12. CLASSIC: Code Breaker (55)
            for (i in 0 until 55) {
                val diff = difficultyFor(i, 55)
                val theme = puzzleThemes[(i + 7) % puzzleThemes.size]
                val len = if (diff == GameDifficulty.EASY) 3 else 4
                add(
                    GameItem(
                        id = "code_$i",
                        number = num++,
                        title = "شفرة $theme #${i + 1}",
                        description = "اكتشف تسلسل الألوان السري (${len} خانات) عبر التلميحات",
                        category = GameCategory.CLASSIC,
                        engine = GameEngine.CODE_BREAKER,
                        difficulty = diff,
                        seed = 12000 + i,
                        gridSize = len,
                        speedLevel = 10 - (i % 3),
                        targetValue = 200
                    )
                )
            }

            // 13. REACTION: Simon Pattern (60)
            for (i in 0 until 60) {
                val diff = difficultyFor(i, 60)
                val theme = spaceThemes[(i + 5) % spaceThemes.size]
                add(
                    GameItem(
                        id = "simon_$i",
                        number = num++,
                        title = "إيقاع $theme #${i + 1}",
                        description = "احفظ تسلسل المربعات المضيئة وكرره بنفس الترتيب",
                        category = GameCategory.REACTION,
                        engine = GameEngine.SIMON_PATTERN,
                        difficulty = diff,
                        seed = 13000 + i,
                        speedLevel = 1 + (i % 4),
                        targetValue = 6 + (i % 7)
                    )
                )
            }

            // 14. REACTION: Reaction Timer Solo (45)
            for (i in 0 until 45) {
                val diff = difficultyFor(i, 45)
                val theme = spaceThemes[(i + 11) % spaceThemes.size]
                add(
                    GameItem(
                        id = "react_solo_$i",
                        number = num++,
                        title = "وميض $theme #${i + 1}",
                        description = "انقر فور تحول الشاشة إلى الأخضر واختبر سرعتك",
                        category = GameCategory.REACTION,
                        engine = GameEngine.REACTION_DUEL,
                        difficulty = diff,
                        seed = 14000 + i,
                        speedLevel = 1 + (i % 4),
                        targetValue = 350 - (i % 4) * 30,
                        twoPlayer = false
                    )
                )
            }

            // 15. TRIVIA: Arabic Quiz (75)
            for (i in 0 until 75) {
                val diff = difficultyFor(i, 75)
                val theme = triviaThemes[i % triviaThemes.size]
                add(
                    GameItem(
                        id = "trivia_$i",
                        number = num++,
                        title = "$theme #${i + 1}",
                        description = "تحدي معلومات عامة وذكاء عربي بدون إنترنت",
                        category = GameCategory.TRIVIA,
                        engine = GameEngine.TRIVIA_QUIZ,
                        difficulty = diff,
                        seed = 15000 + i,
                        speedLevel = i % 5,
                        targetValue = 100
                    )
                )
            }

            // 16. LOCAL 2-PLAYER: Same Phone Battles (50 total across 5 duel engines!)
            for (i in 0 until 10) {
                add(
                    GameItem(
                        id = "p2_ttt_$i",
                        number = num++,
                        title = "إكس أو ثنائي — جولة #${i + 1}",
                        description = "مواجهة مباشرة على نفس الهاتف (${if (i % 2 == 0) "3×3" else "4×4"})",
                        category = GameCategory.LOCAL_2P,
                        engine = GameEngine.TIC_TAC_TOE,
                        difficulty = if (i % 2 == 0) GameDifficulty.EASY else GameDifficulty.MEDIUM,
                        seed = 16000 + i,
                        gridSize = if (i % 2 == 0) 3 else 4,
                        twoPlayer = true
                    )
                )
                add(
                    GameItem(
                        id = "p2_c4_$i",
                        number = num++,
                        title = "أربعة في صف ثنائي #${i + 1}",
                        description = "تنافس مع صديقك لصف 4 أقراص متتالية",
                        category = GameCategory.LOCAL_2P,
                        engine = GameEngine.CONNECT_FOUR,
                        difficulty = GameDifficulty.MEDIUM,
                        seed = 16100 + i,
                        gridSize = 7,
                        twoPlayer = true
                    )
                )
                add(
                    GameItem(
                        id = "p2_tap_$i",
                        number = num++,
                        title = "حرب النقر المزدوجة #${i + 1}",
                        description = "شاشة مقسومة — اضغط أسرع من خصمك لانتزاع الفوز!",
                        category = GameCategory.LOCAL_2P,
                        engine = GameEngine.TAP_DUEL,
                        difficulty = GameDifficulty.HARD,
                        seed = 16200 + i,
                        targetValue = 16 + (i % 4) * 4,
                        twoPlayer = true
                    )
                )
                add(
                    GameItem(
                        id = "p2_react_$i",
                        number = num++,
                        title = "مبارزة رد الفعل #${i + 1}",
                        description = "الأول الذي ينقر عند الوميض الأخضر يفوز بالنقطة!",
                        category = GameCategory.LOCAL_2P,
                        engine = GameEngine.REACTION_DUEL,
                        difficulty = GameDifficulty.MEDIUM,
                        seed = 16300 + i,
                        targetValue = 5,
                        twoPlayer = true
                    )
                )
                add(
                    GameItem(
                        id = "p2_math_$i",
                        number = num++,
                        title = "مبارزة الحساب السريع #${i + 1}",
                        description = "سباق ذكاء مزدوج على شاشة واحدة — من الأسرع؟",
                        category = GameCategory.LOCAL_2P,
                        engine = GameEngine.SPEED_MATH,
                        difficulty = difficultyFor(i, 10),
                        seed = 16400 + i,
                        speedLevel = 1 + (i % 4),
                        targetValue = 7,
                        twoPlayer = true
                    )
                )
            }
        }
    }

    // Featured showcase picked from distinct engines
    val featuredGames: List<GameItem> by lazy {
        listOfNotNull(
            allGames.firstOrNull { it.id == "snake_0" },
            allGames.firstOrNull { it.id == "g2048_1" },
            allGames.firstOrNull { it.id == "stars_0" },
            allGames.firstOrNull { it.id == "c4_ai_0" },
            allGames.firstOrNull { it.id == "meteor_0" },
            allGames.firstOrNull { it.id == "memory_0" },
            allGames.firstOrNull { it.id == "trivia_0" },
            allGames.firstOrNull { it.id == "p2_tap_0" }
        )
    }

    val localTwoPlayerGames: List<GameItem> by lazy {
        allGames.filter { it.category == GameCategory.LOCAL_2P }
    }

    fun countByCategory(category: GameCategory): Int =
        allGames.count { it.category == category }
}
