package ir.avan.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** نام کودک در قصه‌ها از پروفایل فعال می‌آید و هیچ نام ثابتی در متن‌ها نیست. */
class ChildNameTest {

    @Test
    fun `story texts render the active child name everywhere`() {
        for (name in listOf("سارا", "علی")) {
            var seen = 0
            for (story in STORIES) {
                for (page in story.pages) {
                    val rendered = page.textFor(name)
                    assertFalse("جای‌نگهدار نام در قصه‌ی ${story.title} مانده: $rendered", rendered.contains("{نام}"))
                    assertFalse("نام ثابت در قصه‌ی ${story.title}: $rendered", rendered.contains("آوان"))
                    if (rendered.contains(name)) seen++
                }
                val prompt = story.quiz.promptFor(name)
                assertFalse(prompt.contains("{نام}"))
                assertFalse(prompt.contains("آوان"))
                val explanation = story.quiz.explanationFor(name)
                assertFalse(explanation.contains("{نام}"))
                assertFalse(explanation.contains("آوان"))
            }
            assertTrue("نام $name باید در قصه‌ها دیده شود", seen > 10)
        }
    }

    @Test
    fun `possessive forms read correctly with arbitrary names`() {
        val cookie = STORIES.first { it.title.contains("شیرینی") }
        assertTrue(cookie.pages.any { it.textFor("سارا").contains("مادر سارا") })
        val pencil = STORIES.first { it.title.contains("مداد") }
        assertTrue(pencil.pages.any { it.textFor("علی").contains("دوست علی") })
        assertTrue(pencil.pages.any { it.textFor("سارا").contains("برای سارا مانده است") })
    }

    @Test
    fun `blank name falls back to hero`() {
        assertEquals("سلام قهرمان!", renderChildName("سلام {نام}!", ""))
        assertEquals("سلام قهرمان!", renderChildName("سلام {نام}!", null))
        assertEquals("سلام قهرمان!", renderChildName("سلام {نام}!", "   "))
        val first = STORIES.first().pages.first().textFor("")
        assertTrue(first.contains("قهرمان"))
        assertFalse(first.contains("{نام}"))
    }

    @Test
    fun `story question speech uses child name and has no digits`() {
        val quiz = STORIES.first { it.quiz.prompt.contains("{نام}") }.quiz
        val spoken = VoiceText.speakableStoryQuestion(quiz, "سارا")
        assertTrue(spoken.contains("سارا"))
        assertFalse(spoken.contains("{نام}"))
        assertFalse(spoken.any { it.isDigit() })
    }
}
