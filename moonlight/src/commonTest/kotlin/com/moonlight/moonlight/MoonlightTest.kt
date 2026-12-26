package com.moonlight.moonlight

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MoonlightTest {

    private val state = MoonlightState(initialDecorated = true)
    private val steps = listOf(
        MoonlightStep(id = "first", title = "One", text = "First text"),
        MoonlightStep(ids = listOf("first", "second"), title = "Two", text = "Second text"),
    )

    private fun walkthrough(test: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            setContent {
                Moonlight(state = state, steps = steps) {
                    Column {
                        Text("A", Modifier.size(50.dp).moonlightTarget(state, "first"))
                        Text("B", Modifier.size(50.dp).moonlightTarget(state, "second"))
                    }
                }
            }
            test()
        }

    @Test
    fun stepsGoForwardAndBackAndEndByHidingTheWalkthrough() = walkthrough {
        onNodeWithText("First text").assertIsDisplayed()
        onNodeWithText("1 / 2").assertIsDisplayed()

        onNodeWithContentDescription("Next").performClick()
        onNodeWithText("Second text").assertIsDisplayed()

        onNodeWithContentDescription("Back").performClick()
        onNodeWithText("First text").assertIsDisplayed()

        onNodeWithContentDescription("Next").performClick()
        onNodeWithText("Finish").performClick()
        onNodeWithText("Second text").assertDoesNotExist()
        assertFalse(state.isVisible)
        assertEquals(0, state.currentStepIndex)
    }

    @Test
    fun skipHidesTheWalkthrough() = walkthrough {
        onNodeWithText("Skip").performClick()

        onNodeWithText("First text").assertDoesNotExist()
        onNodeWithText("A").assertIsDisplayed()
    }

    @Test
    fun aStepWithoutItsTargetShowsNoCard() = runComposeUiTest {
        setContent { Moonlight(state = state, steps = steps) { Text("content") } }

        onNodeWithText("content").assertIsDisplayed()
        onNodeWithText("First text").assertDoesNotExist()
        assertTrue(state.isVisible)
    }
}
