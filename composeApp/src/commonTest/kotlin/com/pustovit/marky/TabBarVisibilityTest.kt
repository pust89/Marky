package com.pustovit.marky

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TabBarVisibilityTest {
    @Test
    fun `the bar is visible only on the two lists`() {
        assertTrue(tabBarVisible(ShellScreen.DayList))
        assertTrue(tabBarVisible(ShellScreen.NoteList))
        assertFalse(tabBarVisible(ShellScreen.Day))
        assertFalse(tabBarVisible(ShellScreen.Task))
        assertFalse(tabBarVisible(ShellScreen.Note))
        assertFalse(tabBarVisible(ShellScreen.Search))
    }
}
