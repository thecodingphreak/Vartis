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