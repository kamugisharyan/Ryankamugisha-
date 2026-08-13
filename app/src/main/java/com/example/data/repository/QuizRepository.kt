package com.example.data.repository

import com.example.data.database.CustomQuestionEntity
import com.example.data.database.CustomQuizEntity
import com.example.data.database.QuizDao
import com.example.data.database.ScoreRecord
import com.example.data.model.Difficulty
import com.example.data.model.Question
import com.example.data.model.QuizCategory
import kotlinx.coroutines.flow.Flow

class QuizRepository(private val quizDao: QuizDao) {

    val allScores: Flow<List<ScoreRecord>> = quizDao.getAllScores()
    val topScores: Flow<List<ScoreRecord>> = quizDao.getTopScores(15)
    val customQuizzes: Flow<List<CustomQuizEntity>> = quizDao.getAllCustomQuizzes()

    suspend fun saveScore(
        playerName: String,
        category: String,
        score: Int,
        totalQuestions: Int,
        accuracyPercentage: Float,
        mode: String
    ) {
        val record = ScoreRecord(
            playerName = playerName,
            category = category,
            score = score,
            totalQuestions = totalQuestions,
            accuracyPercentage = accuracyPercentage,
            mode = mode
        )
        quizDao.insertScore(record)
    }

    suspend fun createCustomQuiz(
        title: String,
        description: String,
        questions: List<Question>
    ): Long {
        val quizEntity = CustomQuizEntity(
            title = title,
            description = description,
            category = "Custom"
        )
        val quizId = quizDao.insertCustomQuiz(quizEntity).toInt()
        val questionEntities = questions.map { q ->
            CustomQuestionEntity(
                quizId = quizId,
                questionText = q.text,
                optionA = q.options.getOrNull(0) ?: "",
                optionB = q.options.getOrNull(1) ?: "",
                optionC = q.options.getOrNull(2) ?: "",
                optionD = q.options.getOrNull(3) ?: "",
                correctOptionIndex = q.correctOptionIndex,
                explanation = q.explanation
            )
        }
        quizDao.insertCustomQuestions(questionEntities)
        return quizId.toLong()
    }

    suspend fun deleteCustomQuiz(quizId: Int) {
        quizDao.deleteCustomQuestionsForQuiz(quizId)
        quizDao.deleteCustomQuiz(quizId)
    }

    fun getCategories(): List<QuizCategory> {
        return listOf(
            QuizCategory(
                id = "mix",
                title = "Ultimate Mix",
                description = "Test your skills with random trivia questions across all subjects!",
                colorHex = 0xFF4F46E5,
                iconName = "auto_awesome",
                questionCount = builtInQuestions.size
            ),
            QuizCategory(
                id = "heritage",
                title = "East African Heritage",
                description = "Explore Uganda's rich history, iconic geography, wildlife, and culture.",
                colorHex = 0xFF059669,
                iconName = "landscape",
                questionCount = builtInQuestions.count { it.category == "heritage" }
            ),
            QuizCategory(
                id = "science",
                title = "Science & Tech",
                description = "Discover facts about space, physics, computing, AI, and innovations.",
                colorHex = 0xFF2563EB,
                iconName = "science",
                questionCount = builtInQuestions.count { it.category == "science" }
            ),
            QuizCategory(
                id = "geo",
                title = "World Geography",
                description = "Capitals, world wonders, mountain peaks, oceans, and country borders.",
                colorHex = 0xFFD97706,
                iconName = "public",
                questionCount = builtInQuestions.count { it.category == "geo" }
            ),
            QuizCategory(
                id = "history",
                title = "World History",
                description = "Famous empires, historical moments, great inventors, and milestones.",
                colorHex = 0xFF7C3AED,
                iconName = "history_edu",
                questionCount = builtInQuestions.count { it.category == "history" }
            ),
            QuizCategory(
                id = "sports",
                title = "Sports & Fitness",
                description = "World cup moments, Olympic records, legends, and game rules.",
                colorHex = 0xFFDC2626,
                iconName = "sports_soccer",
                questionCount = builtInQuestions.count { it.category == "sports" }
            )
        )
    }

    fun getQuestionsForCategory(categoryId: String): List<Question> {
        val questions = if (categoryId == "mix") {
            builtInQuestions.shuffled()
        } else {
            builtInQuestions.filter { it.category == categoryId }.shuffled()
        }
        return if (questions.isEmpty()) builtInQuestions.shuffled().take(10) else questions
    }

    companion object {
        val builtInQuestions = listOf(
            // East African Heritage & Uganda
            Question(
                id = "h1",
                text = "What is the official currency of Uganda?",
                options = listOf("Ugandan Shilling", "Kenyan Shilling", "Rwanda Franc", "East African Pound"),
                correctOptionIndex = 0,
                category = "heritage",
                explanation = "The official currency of Uganda is the Ugandan Shilling (UGX), issued by the Bank of Uganda.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "h2",
                text = "Which lake is the largest freshwater lake in Africa and borders Uganda?",
                options = listOf("Lake Tanganyika", "Lake Victoria", "Lake Malawi", "Lake Albert"),
                correctOptionIndex = 1,
                category = "heritage",
                explanation = "Lake Victoria is Africa's largest lake by area and the chief reservoir of the River Nile.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "h3",
                text = "What national park in Uganda is world-famous for habituated mountain gorilla tracking?",
                options = listOf("Murchison Falls National Park", "Bwindi Impenetrable National Park", "Queen Elizabeth National Park", "Kidepo Valley National Park"),
                correctOptionIndex = 1,
                category = "heritage",
                explanation = "Bwindi Impenetrable National Park is a UNESCO World Heritage site harboring nearly half of the world's mountain gorillas.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "h4",
                text = "Which majestic waterfall in Uganda features the Nile forcing through a narrow 7-meter gorge?",
                options = listOf("Victoria Falls", "Murchison Falls", "Sipi Falls", "Kalambo Falls"),
                correctOptionIndex = 1,
                category = "heritage",
                explanation = "At Murchison Falls (also known as Kabalega Falls), the River Nile forces its way through a narrow gap in the rocks before plunging 43 meters.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "h5",
                text = "What bird appears prominently on the national flag and coat of arms of Uganda?",
                options = listOf("Crowned Crane", "African Fish Eagle", "Marabou Stork", "Flamingo"),
                correctOptionIndex = 0,
                category = "heritage",
                explanation = "The Grey Crowned Crane (Crested Crane) is the national bird of Uganda, symbolising gentleness and peace.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "h6",
                text = "Which mountain range in East Africa is known as the 'Mountains of the Moon'?",
                options = listOf("Mount Kilimanjaro", "Rwenzori Mountains", "Mount Elgon", "Drakensberg"),
                correctOptionIndex = 1,
                category = "heritage",
                explanation = "The Rwenzori Mountains on the border of Uganda and DRC are famous for snow-capped peaks right on the equator.",
                difficulty = Difficulty.MEDIUM
            ),

            // Science & Tech
            Question(
                id = "s1",
                text = "What does 'AI' stand for in modern computing technology?",
                options = listOf("Automated Interface", "Artificial Intelligence", "Advanced Integration", "Algorithmic Index"),
                correctOptionIndex = 1,
                category = "science",
                explanation = "Artificial Intelligence refers to computer systems capable of performing tasks that typically require human intelligence.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "s2",
                text = "Which planet in our solar system is known as the Red Planet?",
                options = listOf("Venus", "Mars", "Jupiter", "Saturn"),
                correctOptionIndex = 1,
                category = "science",
                explanation = "Mars gets its reddish color from iron oxide (rust) present on its surface.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "s3",
                text = "What is the hardest known natural substance on Earth?",
                options = listOf("Quartz", "Titanium", "Diamond", "Graphene"),
                correctOptionIndex = 2,
                category = "science",
                explanation = "Diamond ranks 10 on the Mohs scale of mineral hardness, making it the hardest natural material.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "s4",
                text = "Which company created the Kotlin programming language used for modern Android apps?",
                options = listOf("Google", "Microsoft", "JetBrains", "Apple"),
                correctOptionIndex = 2,
                category = "science",
                explanation = "Kotlin was developed by JetBrains in 2011 and officially adopted by Google as the preferred language for Android in 2019.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "s5",
                text = "What chemical element has the symbol 'O' and atomic number 8?",
                options = listOf("Osmium", "Oxygen", "Oganesson", "Gold"),
                correctOptionIndex = 1,
                category = "science",
                explanation = "Oxygen makes up roughly 21% of Earth's atmosphere and is essential for respiration.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "s6",
                text = "What is the speed of light in a vacuum approximately?",
                options = listOf("150,000 km/s", "300,000 km/s", "500,000 km/s", "1,000,000 km/s"),
                correctOptionIndex = 1,
                category = "science",
                explanation = "The speed of light in vacuum is exactly 299,792,458 meters per second (approx. 300,000 km/s).",
                difficulty = Difficulty.HARD
            ),

            // Geography
            Question(
                id = "g1",
                text = "What is the capital city of France?",
                options = listOf("Lyon", "Marseille", "Paris", "Nice"),
                correctOptionIndex = 2,
                category = "geo",
                explanation = "Paris is the capital and most populous city of France.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "g2",
                text = "Which is the largest continent on Earth by land area?",
                options = listOf("Africa", "North America", "Asia", "Europe"),
                correctOptionIndex = 2,
                category = "geo",
                explanation = "Asia covers approximately 30% of Earth's total land area.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "g3",
                text = "Which river is historically considered the longest river in the world?",
                options = listOf("Amazon River", "Nile River", "Yangtze River", "Mississippi River"),
                correctOptionIndex = 1,
                category = "geo",
                explanation = "The Nile River stretches over 6,650 kilometers (4,130 miles) from East Africa to the Mediterranean Sea.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "g4",
                text = "Mount Everest is located on the border between Nepal and which country?",
                options = listOf("India", "China (Tibet)", "Bhutan", "Pakistan"),
                correctOptionIndex = 1,
                category = "geo",
                explanation = "Mount Everest's summit ridge marks the international border between Nepal and China's Tibet Autonomous Region.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "g5",
                text = "Which ocean is the largest and deepest on Earth?",
                options = listOf("Atlantic Ocean", "Indian Ocean", "Pacific Ocean", "Arctic Ocean"),
                correctOptionIndex = 2,
                category = "geo",
                explanation = "The Pacific Ocean covers more than 30% of the Earth's surface.",
                difficulty = Difficulty.EASY
            ),

            // History
            Question(
                id = "h_hist1",
                text = "In which ancient civilization were the Pyramids of Giza constructed?",
                options = listOf("Ancient Mesopotamia", "Ancient Greece", "Ancient Egypt", "Roman Empire"),
                correctOptionIndex = 2,
                category = "history",
                explanation = "The Pyramids of Giza were built during Egypt's Old Kingdom era around 2500 BCE.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "h_hist2",
                text = "Who was the first President of the United States?",
                options = listOf("Thomas Jefferson", "George Washington", "Abraham Lincoln", "Benjamin Franklin"),
                correctOptionIndex = 1,
                category = "history",
                explanation = "George Washington served as the first U.S. President from 1789 to 1797.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "h_hist3",
                text = "Which world-transforming event began in 1914 and ended in 1918?",
                options = listOf("World War I", "World War II", "The Cold War", "American Civil War"),
                correctOptionIndex = 0,
                category = "history",
                explanation = "World War I lasted from July 28, 1914 to November 11, 1918.",
                difficulty = Difficulty.MEDIUM
            ),
            Question(
                id = "h_hist4",
                text = "Who discovered penicillin, revolutionized modern medicine in 1928?",
                options = listOf("Louis Pasteur", "Alexander Fleming", "Marie Curie", "Edward Jenner"),
                correctOptionIndex = 1,
                category = "history",
                explanation = "Alexander Fleming noticed penicillin mold destroying bacterial cultures in his London lab in 1928.",
                difficulty = Difficulty.MEDIUM
            ),

            // Sports
            Question(
                id = "sp1",
                text = "How many players are on the field for one team in a standard association football (soccer) match?",
                options = listOf("9", "10", "11", "12"),
                correctOptionIndex = 2,
                category = "sports",
                explanation = "Each team plays with 11 players, including one designated goalkeeper.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "sp2",
                text = "How often are the Summer Olympic Games traditionally held?",
                options = listOf("Every 2 years", "Every 4 years", "Every 5 years", "Every year"),
                correctOptionIndex = 1,
                category = "sports",
                explanation = "The Olympic Games occur every 4 years, alternating between Summer and Winter games every 2 years.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "sp3",
                text = "Which legendary sprinter holds the world record for the 100-meter dash at 9.58 seconds?",
                options = listOf("Carl Lewis", "Usain Bolt", "Tyson Gay", "Yohan Blake"),
                correctOptionIndex = 1,
                category = "sports",
                explanation = "Usain Bolt set the phenomenal 9.58s world record at the 2009 World Athletics Championships in Berlin.",
                difficulty = Difficulty.EASY
            ),
            Question(
                id = "sp4",
                text = "What is the maximum score possible in a single frame of ten-pin bowling?",
                options = listOf("10", "20", "30", "50"),
                correctOptionIndex = 2,
                category = "sports",
                explanation = "A strike in bowling awards 10 points plus the total pinfall of the next two rolls, making 30 the maximum per frame.",
                difficulty = Difficulty.MEDIUM
            )
        )
    }
}
