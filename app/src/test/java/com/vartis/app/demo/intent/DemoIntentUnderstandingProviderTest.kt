package com.vartis.app.demo.intent

import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.domain.intent.IntentUnderstandingResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoIntentUnderstandingProviderTest {

    @Test
    fun `a complete product request is actionable in one turn`() = runBlocking {
        val engine = IntentUnderstandingEngine(
            DemoIntentUnderstandingProvider()
        )

        val result = engine.start(
            "I want an RTX 5070 laptop under ₹1.2 lakh."
        )

        assertTrue(result is IntentUnderstandingResult.Actionable)
        assertEquals(
            "product",
            (result as IntentUnderstandingResult.Actionable).intent.domain
        )
    }

    @Test
    fun `a vague jobs request reaches actionable after clarification`() = runBlocking {
        val engine = IntentUnderstandingEngine(
            DemoIntentUnderstandingProvider()
        )

        val turn1 = engine.start(
            "I want a job internship."
        ) as IntentUnderstandingResult.NeedsClarification

        val turn2 = engine.continueWith(
            previousResult = turn1,
            userMessage = "Backend development."
        ) as IntentUnderstandingResult.NeedsClarification

        val turn3 = engine.continueWith(
            previousResult = turn2,
            userMessage = "Bangalore."
        )

        assertTrue(
            turn3 is IntentUnderstandingResult.Actionable
        )

        val attrs = (turn3 as IntentUnderstandingResult.Actionable)
            .intent
            .attributes
            .associate { it.key to it.values }

        assertEquals(
            listOf("backend"),
            attrs["role"]
        )

        assertEquals(
            listOf("Bangalore"),
            attrs["location"]
        )
    }
}
class AnnouncementIntentTest {

    private val engine = IntentUnderstandingEngine(DemoIntentUnderstandingProvider())

    private fun attrs(result: IntentUnderstandingResult) =
        result.intent.attributes.associate { it.key to it.values }

    @Test
    fun `a complete announcement request is actionable in one turn`() = runBlocking {
        val result = engine.start("Notify me when IIT Madras opens admissions for 2027.")

        assertTrue(result is IntentUnderstandingResult.Actionable)
        assertEquals("announcement", result.intent.domain)
        assertEquals(listOf("IIT Madras"), attrs(result)["institution"])
        assertEquals(listOf("Admissions opening"), attrs(result)["announcement"])
        assertEquals(listOf("2027"), attrs(result)["cycle"])
    }

    @Test
    fun `example prompts resolve institution and announcement type`() = runBlocking {
        val cases = mapOf(
            "Tell me when GATE 2027 admit cards are released." to ("GATE" to "Admit card release"),
            "Notify me when the next NSP scholarship application window opens." to
                    ("National Scholarship Portal" to "Application window opening"),
            "Tell me when UPSC publishes its next recruitment notification." to ("UPSC" to "Recruitment notification"),
        )
        cases.forEach { (prompt, expected) ->
            val result = engine.start(prompt)
            assertTrue(prompt, result is IntentUnderstandingResult.Actionable)
            assertEquals(prompt, listOf(expected.first), attrs(result)["institution"])
            assertEquals(prompt, listOf(expected.second), attrs(result)["announcement"])
        }
    }

    @Test
    fun `an unknown institution is extracted from the phrasing`() = runBlocking {
        val result = engine.start("Tell me when Anna University releases semester results.")

        assertTrue(result is IntentUnderstandingResult.Actionable)
        assertEquals(listOf("Anna University"), attrs(result)["institution"])
        assertEquals(listOf("Results declaration"), attrs(result)["announcement"])
    }

    @Test
    fun `a missing institution is asked for, then the answer completes the intent`() = runBlocking {
        val turn1 = engine.start("Let me know when admit cards come out")
        assertTrue(turn1 is IntentUnderstandingResult.NeedsClarification)
        assertEquals("institution", (turn1 as IntentUnderstandingResult.NeedsClarification).question.missingAttributeKey)

        val turn2 = engine.continueWith(turn1, "GATE")
        assertTrue(turn2 is IntentUnderstandingResult.Actionable)
        assertEquals(listOf("GATE"), attrs(turn2)["institution"])
        assertEquals(listOf("Admit card release"), attrs(turn2)["announcement"])
        assertEquals("Let me know when admit cards come out", turn2.intent.rawExpression)
    }
}
