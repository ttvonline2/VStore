package vang.truong.vnote.ui

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import vang.truong.vnote.data.sync.SyncManager
import vang.truong.vnote.domain.model.AuthUser
import vang.truong.vnote.domain.model.SyncStatus
import vang.truong.vnote.domain.repository.AuthRepository
import vang.truong.vnote.ui.settings.SettingsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleUser = AuthUser(
        id = "uid-1",
        displayName = "Test User",
        email = "test@example.com",
        photoUrl = null
    )

    private val userFlow = MutableStateFlow<AuthUser?>(null)
    private val syncStatusFlow = MutableStateFlow<SyncStatus>(SyncStatus.Idle)

    private val authRepository = mockk<AuthRepository> {
        every { observeCurrentUser() } returns userFlow
        coEvery { signOut() } answers { userFlow.value = null }
    }

    private val syncManager = mockk<SyncManager>(relaxed = true) {
        every { syncStatus } returns syncStatusFlow
    }

    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = SettingsViewModel(authRepository, syncManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has no user and idle sync status`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.currentUser)
            assertEquals(SyncStatus.Idle, state.syncStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState reflects signed-in user`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial
            userFlow.value = sampleUser
            testDispatcher.scheduler.advanceUntilIdle()
            val state = awaitItem()
            assertEquals(sampleUser, state.currentUser)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signOut clears current user`() = runTest {
        userFlow.value = sampleUser
        viewModel.uiState.test {
            awaitItem() // initial with user
            viewModel.signOut()
            testDispatcher.scheduler.advanceUntilIdle()
            coVerify { authRepository.signOut() }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState reflects sync status changes`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial Idle
            syncStatusFlow.value = SyncStatus.Syncing
            testDispatcher.scheduler.advanceUntilIdle()
            val syncingState = awaitItem()
            assertEquals(SyncStatus.Syncing, syncingState.syncStatus)
            syncStatusFlow.value = SyncStatus.Synced
            testDispatcher.scheduler.advanceUntilIdle()
            val syncedState = awaitItem()
            assertEquals(SyncStatus.Synced, syncedState.syncStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState reflects offline sync status`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            syncStatusFlow.value = SyncStatus.Offline
            testDispatcher.scheduler.advanceUntilIdle()
            val state = awaitItem()
            assertTrue(state.syncStatus is SyncStatus.Offline)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearError removes error message`() = runTest {
        viewModel.clearError()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
