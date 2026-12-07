package com.aranguriapps.learnwall.ui

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.local.AppPreferences
import com.aranguriapps.learnwall.domain.model.ENTRY_MIN_LENGTH
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.ui.screens.entry.NewEntryEffect
import com.aranguriapps.learnwall.ui.screens.entry.NewEntryUiEvent
import com.aranguriapps.learnwall.ui.screens.entry.NewEntryViewModel
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NewEntryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val subjects =
        listOf(
            Subject("s1", "Operating Systems", SubjectKind.Course, 0, SubjectIcons.COURSE, null, false),
            Subject("s2", "Kotlin", SubjectKind.SelfStudy, 2, SubjectIcons.SELF_STUDY, null, false),
        )
    private val longText = "A deadlock needs mutual exclusion, hold and wait, no preemption and circular wait at once."
    private val preferences = AppPreferences(MapSettings())
    private val repository = FakeEntryRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun remembersTheLastUsedSubject() {
        preferences.lastSubjectId = "s2"
        val viewModel = NewEntryViewModel(repository, preferences)

        viewModel.onEvent(NewEntryUiEvent.Start(subjects, alreadyLoggedToday = false))

        assertEquals("s2", viewModel.state.value.selectedSubjectId)
    }

    @Test
    fun postingNeedsTheMinimumLength() {
        val viewModel = NewEntryViewModel(repository, preferences)
        viewModel.onEvent(NewEntryUiEvent.Start(subjects, alreadyLoggedToday = false))

        viewModel.onEvent(NewEntryUiEvent.ContentChanged("x".repeat(ENTRY_MIN_LENGTH - 1)))
        assertFalse(viewModel.state.value.canPost)

        viewModel.onEvent(NewEntryUiEvent.ContentChanged(longText))
        assertTrue(viewModel.state.value.canPost)
    }

    @Test
    fun postsTrimmedEntryAndRemembersTheSubject() =
        runTest(dispatcher) {
            val viewModel = NewEntryViewModel(repository, preferences)
            viewModel.onEvent(NewEntryUiEvent.Start(subjects, alreadyLoggedToday = false))
            viewModel.onEvent(NewEntryUiEvent.SubjectSelected("s2"))
            viewModel.onEvent(NewEntryUiEvent.ContentChanged("  $longText  "))
            viewModel.onEvent(NewEntryUiEvent.OpenQuestionChanged("   "))
            viewModel.onEvent(NewEntryUiEvent.ConfidenceSelected(9))

            viewModel.onEvent(NewEntryUiEvent.Post)
            advanceUntilIdle()

            val posted = repository.created.single()
            assertEquals("s2", posted.subjectId)
            assertEquals(longText, posted.content)
            assertNull(posted.openQuestion)
            assertEquals(5, posted.confidence)
            assertEquals("s2", preferences.lastSubjectId)
            assertEquals(NewEntryEffect.Posted, viewModel.effects.first())
        }

    @Test
    fun failedPostKeepsTheTextAndShowsAnError() =
        runTest(dispatcher) {
            repository.failure = DomainError.Network()
            val viewModel = NewEntryViewModel(repository, preferences)
            viewModel.onEvent(NewEntryUiEvent.Start(subjects, alreadyLoggedToday = true))
            viewModel.onEvent(NewEntryUiEvent.ContentChanged(longText))

            viewModel.onEvent(NewEntryUiEvent.Post)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertFalse(state.isSubmitting)
            assertNotNull(state.error)
            assertEquals(longText, state.content)
        }
}
