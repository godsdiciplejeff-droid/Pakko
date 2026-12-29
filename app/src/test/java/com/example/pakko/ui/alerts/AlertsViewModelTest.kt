package com.example.pakko.ui.alerts

import com.example.pakko.domain.model.Alert
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.testing.FakeAlertRepository
import com.example.pakko.testing.MainDispatcherRule
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlertsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAlertRepository(
        listOf(
            Alert(1, 1, PackageStatus.OUT_FOR_DELIVERY, "Out for delivery", "msg", 3),
            Alert(2, 2, PackageStatus.IN_TRANSIT, "Arrived", "msg", 2),
            Alert(3, 3, PackageStatus.DELIVERED, "Delivered", "msg", 1, isRead = true),
        ),
    )
    // Lazy so the ViewModel is created after MainDispatcherRule has set Dispatchers.Main.
    private val viewModel by lazy { AlertsViewModel(repository) }

    @Test
    fun filters_andUnreadCount() = runTest {
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        assertEquals(2, viewModel.uiState.value.unreadCount)
        viewModel.onFilterChange(AlertFilter.UNREAD)
        assertEquals(listOf(1L, 2L), viewModel.uiState.value.alerts.map { it.id })
        viewModel.onFilterChange(AlertFilter.OUT_FOR_DELIVERY)
        assertEquals(listOf(1L), viewModel.uiState.value.alerts.map { it.id })
    }

    @Test
    fun openingAndMarkAllRead_updateUnreadCount() = runTest {
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        viewModel.onAlertOpened(viewModel.uiState.value.alerts.first())
        assertEquals(1, viewModel.uiState.value.unreadCount)

        viewModel.onMarkAllRead()
        assertEquals(0, viewModel.uiState.value.unreadCount)
    }
}
