package com.example.pakko.ui.packagelist

import com.example.pakko.domain.model.Carrier
import com.example.pakko.testing.FakePackageRepository
import com.example.pakko.testing.MainDispatcherRule
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class PackageListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakePackageRepository()

    @Test
    fun uiState_emitsPackagesFromRepository() = runTest {
        val viewModel = PackageListViewModel(repository)
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        repository.addPackage("1Z999AA10123456784", Carrier.UPS, "Headphones")

        val state = viewModel.uiState.value as PackageListUiState.Success
        assertEquals(listOf("Headphones"), state.packages.map { it.label })
    }

    @Test
    fun onRefresh_callsRepositoryAndClearsRefreshing() = runTest {
        val viewModel = PackageListViewModel(repository)
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        viewModel.onRefresh()

        assertEquals(1, repository.refreshAllCalls)
        assertFalse((viewModel.uiState.value as PackageListUiState.Success).isRefreshing)
    }

    @Test
    fun onRefresh_failure_exposesErrorMessage() = runTest {
        repository.refreshError = RuntimeException("Network down")
        val viewModel = PackageListViewModel(repository)
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        viewModel.onRefresh()

        assertEquals("Network down", (viewModel.uiState.value as PackageListUiState.Success).errorMessage)
        viewModel.onErrorShown()
        assertEquals(null, (viewModel.uiState.value as PackageListUiState.Success).errorMessage)
    }
}
