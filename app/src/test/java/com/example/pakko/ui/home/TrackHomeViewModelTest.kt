package com.example.pakko.ui.home

import com.example.pakko.domain.model.Carrier
import com.example.pakko.testing.FakePackageRepository
import com.example.pakko.testing.MainDispatcherRule
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TrackHomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakePackageRepository()
    // Lazy so the ViewModel is created after MainDispatcherRule has set Dispatchers.Main.
    private val viewModel by lazy { TrackHomeViewModel(repository) }

    private fun kotlinx.coroutines.test.TestScope.collectState() =
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

    @Test
    fun typingUpsNumber_detectsCarrierAndNormalizes() = runTest {
        collectState()

        viewModel.onTrackingNumberChange("1z999aa1 0123456784")

        val form = viewModel.uiState.value.form
        assertEquals("1Z999AA10123456784", form.trackingNumber)
        assertEquals(Carrier.UPS, form.detectedCarrier)
    }

    @Test
    fun onTrack_blank_showsError() = runTest {
        collectState()

        viewModel.onTrack()

        assertEquals("Enter a tracking number", viewModel.uiState.value.form.error)
    }

    @Test
    fun onTrack_valid_addsPackageResetsFormAndOpensIt() = runTest {
        collectState()
        viewModel.onTrackingNumberChange("784920194821")

        viewModel.onTrack()

        val saved = repository.observePackages().first().single()
        assertEquals(Carrier.FEDEX, saved.carrier)
        assertEquals("FedEx package ··4821", saved.label)
        val state = viewModel.uiState.value
        assertEquals(saved.id, state.openPackageId)
        assertEquals("", state.form.trackingNumber)
        assertEquals(listOf(saved.id), state.activeShipments.map { it.id })

        viewModel.onPackageOpened()
        assertNull(viewModel.uiState.value.openPackageId)
    }

    @Test
    fun onTrack_duplicate_showsError() = runTest {
        collectState()
        repository.addPackage("784920194821", Carrier.FEDEX, "Keyboard")
        viewModel.onTrackingNumberChange("784920194821")

        viewModel.onTrack()

        assertEquals("You're already tracking 784920194821", viewModel.uiState.value.form.error)
    }

    @Test
    fun onRefresh_failure_showsMessage() = runTest {
        collectState()
        repository.refreshError = RuntimeException("Network down")

        viewModel.onRefresh()

        assertEquals("Network down", viewModel.uiState.value.message)
        assertEquals(1, repository.refreshAllCalls)
    }
}
