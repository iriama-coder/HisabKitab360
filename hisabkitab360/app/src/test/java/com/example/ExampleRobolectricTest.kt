package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.UserPersona
import com.example.ui.mascot.MunimBrain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context matches HisabBook`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HisabBook", appName)
    }

    @Test
    fun `munim voice parser parses quick chai text correctly`() {
        val parsed = MunimBrain.parseQuickText("50 rupees chai")
        assertEquals(50.0, parsed.amount, 0.01)
        assertEquals("Chai & Sutta", parsed.category)
        assertTrue(parsed.note.contains("Chai", ignoreCase = true))
    }

    @Test
    fun `munim dialogue returns celebration on streak`() {
        val dialogue = MunimBrain.getMascotStatus(
            streakDays = 7,
            daysSinceLastTx = 0,
            totalIncome = 50000.0,
            totalExpense = 12000.0,
            language = AppLanguage.HINGLISH,
            persona = UserPersona.STUDENT
        )
        assertTrue(dialogue.headline.contains("7-Day Streak"))
    }
}
