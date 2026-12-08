package com.pustovit.marky

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.pustovit.marky.core.designsystem.component.MainTab
import kotlin.test.Test

class TabBarVisibilityTest {
    @Test
    fun `each root shows its own tab`() {
        assertThat(selectedTab(ShellScreen.DayList)).isEqualTo(MainTab.Tasks)
        assertThat(selectedTab(ShellScreen.NoteList)).isEqualTo(MainTab.Notes)
        assertThat(selectedTab(ShellScreen.Weather)).isEqualTo(MainTab.Weather)
        assertThat(tabBarVisible(ShellScreen.DayList)).isTrue()
        assertThat(tabBarVisible(ShellScreen.NoteList)).isTrue()
        assertThat(tabBarVisible(ShellScreen.Weather)).isTrue()
    }

    @Test
    fun `nested screens hide the bar and select nothing`() {
        listOf(ShellScreen.Day, ShellScreen.Task, ShellScreen.Note, ShellScreen.Search).forEach { screen ->
            assertThat(tabBarVisible(screen)).isFalse()
            assertThat(selectedTab(screen)).isNull()
        }
    }

    @Test
    fun `a weather destination is the weather screen`() {
        assertThat(
            shellScreenOf(
                dayList = false,
                day = false,
                task = false,
                noteList = false,
                note = false,
                search = false,
                weather = true,
            ),
        ).isEqualTo(ShellScreen.Weather)
    }

    @Test
    fun `no matching destination is not a tab`() {
        assertThat(
            shellScreenOf(
                dayList = false,
                day = false,
                task = false,
                noteList = false,
                note = false,
                search = false,
                weather = false,
            ),
        ).isNull()
    }

    @Test
    fun `a day still wins when weather is also reported`() {
        assertThat(
            shellScreenOf(
                dayList = false,
                day = true,
                task = false,
                noteList = false,
                note = false,
                search = false,
                weather = true,
            ),
        ).isEqualTo(ShellScreen.Day)
    }
}
