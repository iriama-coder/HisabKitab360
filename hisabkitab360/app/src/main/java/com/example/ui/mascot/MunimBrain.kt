package com.example.ui.mascot

import com.example.data.model.AppLanguage
import com.example.data.model.UserPersona

enum class MunimMood {
    HAPPY,
    REMINDING,
    SAD,
    WISE,
    CELEBRATING
}

data class MunimDialogue(
    val mood: MunimMood,
    val headline: String,
    val message: String,
    val actionSuggestion: String? = null
)

object MunimBrain {

    fun getMascotStatus(
        streakDays: Int,
        daysSinceLastTx: Int,
        totalIncome: Double,
        totalExpense: Double,
        language: AppLanguage,
        persona: UserPersona
    ): MunimDialogue {
        val net = totalIncome - totalExpense

        // 1. Inactive check (2+ days without recording)
        if (daysSinceLastTx >= 2) {
            return when (language) {
                AppLanguage.HINGLISH -> MunimDialogue(
                    mood = MunimMood.SAD,
                    headline = "Munim Ghamgeen Hai!",
                    message = "Oye! Do din se hisab nahi likha. Munim udas betha hai! Jaldi se record karo.",
                    actionSuggestion = "Kharcha Record Karo"
                )
                AppLanguage.ENGLISH -> MunimDialogue(
                    mood = MunimMood.SAD,
                    headline = "Munim is feeling sad!",
                    message = "Hey! You haven't recorded any money in 2 days. Don't lose track of your cash!",
                    actionSuggestion = "Add Today's Expense"
                )
                AppLanguage.URDU -> MunimDialogue(
                    mood = MunimMood.SAD,
                    headline = "منیم اداس ہے!",
                    message = "ارے! دو دن سے کوئی اندراج نہیں کیا۔ اپنا حساب مت بھولیں!",
                    actionSuggestion = "خرچہ درج کریں"
                )
            }
        }

        // 2. Celebration (Streak milestones)
        if (streakDays >= 7) {
            return when (language) {
                AppLanguage.HINGLISH -> MunimDialogue(
                    mood = MunimMood.CELEBRATING,
                    headline = "Wah! $streakDays-Day Streak! 🔥",
                    message = "Kamaal kar diya! Aap to bachat ke badshah ban gaye hain! Munim is proud of you!",
                    actionSuggestion = "Streak Maintain Karo"
                )
                AppLanguage.ENGLISH -> MunimDialogue(
                    mood = MunimMood.CELEBRATING,
                    headline = "Boom! $streakDays-Day Streak! 🔥",
                    message = "Unstoppable! You are mastering your finances like a pro! Keep the streak alive!",
                    actionSuggestion = "Keep Going"
                )
                AppLanguage.URDU -> MunimDialogue(
                    mood = MunimMood.CELEBRATING,
                    headline = "واہ! $streakDays دن کا تسلسل! 🔥",
                    message = "زبردست! آپ بچت کے چیمپئن بن چکے ہیں۔ منیم کو فخر ہے!",
                    actionSuggestion = "تسلسل جاری رکھیں"
                )
            }
        }

        // 3. Daily Chai / Expense reminder check
        if (daysSinceLastTx == 1) {
            val customReminder = when (persona) {
                UserPersona.STUDENT -> "Oye! You forgot to add today's chai kharcha aur canteen bill!"
                UserPersona.SHOPKEEPER -> "Sethi sb! Aaj ka galla cash aur udhar ka hisab likha kya?"
                UserPersona.FREELANCER -> "Boss! Aaj ka coffee kharcha ya client milestone note kar lo!"
                UserPersona.OFFICE_WORKER -> "Janab! Petrol aur sham ki chai ka kharcha add karna na bhoolein!"
                UserPersona.ENTREPRENEUR -> "Chief! Daily cash outflow aur vendor receipt enter karo!"
            }

            return when (language) {
                AppLanguage.HINGLISH -> MunimDialogue(
                    mood = MunimMood.REMINDING,
                    headline = "Oye! Hisab yaad hai na?",
                    message = customReminder,
                    actionSuggestion = "+ Quick Add"
                )
                AppLanguage.ENGLISH -> MunimDialogue(
                    mood = MunimMood.REMINDING,
                    headline = "Quick reminder from Munim!",
                    message = "Don't forget to log your daily chai, transit, and small expenses today!",
                    actionSuggestion = "+ Quick Add"
                )
                AppLanguage.URDU -> MunimDialogue(
                    mood = MunimMood.REMINDING,
                    headline = "منیم کی یاد دہانی!",
                    message = "آج کا چائے اور ضروری خرچہ درج کرنا نہ بھولیں!",
                    actionSuggestion = "+ اندراج کریں"
                )
            }
        }

        // 4. Healthy Budget / Active User encouragement
        return when (language) {
            AppLanguage.HINGLISH -> MunimDialogue(
                mood = MunimMood.HAPPY,
                headline = "Munim Khush Hai! ✨",
                message = if (net >= 0) "SubhanAllah! Khata balance positive hai. Bachat karo, aish karo!" else "Thora hath roko, budget cross hone wala hai!",
                actionSuggestion = "Sheet Check Karo"
            )
            AppLanguage.ENGLISH -> MunimDialogue(
                mood = MunimMood.HAPPY,
                headline = "Finances in Control! ✨",
                message = if (net >= 0) "Great discipline! Your net cashflow is healthy today. Keep saving!" else "Careful, expenses are outpacing income this month!",
                actionSuggestion = "Review Cashbook"
            )
            AppLanguage.URDU -> MunimDialogue(
                mood = MunimMood.HAPPY,
                headline = "منیم مطمئن ہے! ✨",
                message = if (net >= 0) "ماشاءاللہ! آپ کا بجٹ بالکل متوازن ہے، بچت جاری رکھیں۔" else "تھوڑا ہاتھ ہلکا رکھیں، خرچ زیادہ ہو رہا ہے۔",
                actionSuggestion = "کھاتہ دیکھیں"
            )
        }
    }

    /**
     * Smart text parser for quick text/voice inputs like:
     * "50 rupees chai", "200 biryani", "1500 petrol", "salary 50000"
     */
    fun parseQuickText(input: String): ParsedVoiceEntry {
        val clean = input.trim().lowercase()
        val digitsRegex = Regex("""(\d+(?:\.\d+)?)""")
        val match = digitsRegex.find(clean)
        val amount = match?.value?.toDoubleOrNull() ?: 0.0

        val textWithoutDigits = clean.replace(digitsRegex, "").replace("rupees", "")
            .replace("rupay", "").replace("rs", "").replace("ka", "").replace("ki", "").trim()

        val isIncome = clean.contains("salary") || clean.contains("aaye") || clean.contains("milay") ||
                clean.contains("pocket money") || clean.contains("income") || clean.contains("profit")

        val guessedCategory = when {
            textWithoutDigits.contains("chai") || textWithoutDigits.contains("tea") || textWithoutDigits.contains("sutta") -> "Chai & Sutta"
            textWithoutDigits.contains("biryani") || textWithoutDigits.contains("food") || textWithoutDigits.contains("khana") || textWithoutDigits.contains("canteen") -> "Food / Meals"
            textWithoutDigits.contains("petrol") || textWithoutDigits.contains("uber") || textWithoutDigits.contains("indrive") || textWithoutDigits.contains("rickshaw") -> "Petrol & Commute"
            textWithoutDigits.contains("rent") || textWithoutDigits.contains("kiraya") -> "House Rent"
            textWithoutDigits.contains("bijli") || textWithoutDigits.contains("bill") || textWithoutDigits.contains("electric") -> "Electricity / Gas"
            textWithoutDigits.contains("book") || textWithoutDigits.contains("notes") || textWithoutDigits.contains("xerox") -> "Books & Xerox"
            textWithoutDigits.contains("client") || textWithoutDigits.contains("project") -> "Client Project"
            textWithoutDigits.contains("galla") || textWithoutDigits.contains("dukan") -> "Daily Galla (Sales)"
            isIncome -> "Income"
            else -> "General Expense"
        }

        return ParsedVoiceEntry(
            amount = amount,
            category = guessedCategory,
            note = if (textWithoutDigits.isNotBlank()) textWithoutDigits.replaceFirstChar { it.uppercase() } else "Quick Entry",
            isIncome = isIncome
        )
    }
}

data class ParsedVoiceEntry(
    val amount: Double,
    val category: String,
    val note: String,
    val isIncome: Boolean
)
