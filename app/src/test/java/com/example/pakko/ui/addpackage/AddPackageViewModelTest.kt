package com.example.pakko.ui.addpackage

import com.example.pakko.domain.model.Carrier
import com.example.pakko.testing.FakePackageRepository
import com.example.pakko.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AddPackageViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakePackageRepository()
    private val viewModel = AddPackageViewModel(repository)

    @Test
    fun onSave_blankTrackingNumber_showsError() {
        viewModel.onSave()

        assertEquals("Enter a tracking number", viewModel.uiState.value.trackingNumberError)
        assertNull(viewModel.uiState.value.savedPackageId)
    }

    @Test
    fun onTrackingNumberChange_normalizesInput() {
        viewModel.onTrackingNumberChange("1z 999 aa1")

        assertEquals("1Z999AA1", viewModel.uiState.value.trackingNumber)
    }

    @Test
    fun onSave_validInput_savesPackageWithFallbackLabel() = runTest {
        viewModel.onTrackingNumberChange("1Z999AA10123456784")
        viewModel.onCarrierChange(Carrier.DHL)

        viewModel.onSave()

        val id = viewModel.uiState.value.savedPackageId
        assertNotNull(id)
        val saved = repository.observePackages().first().single()
        assertEquals(Carrier.DHL, saved.carrier)
        assertEquals("1Z999AA10123456784", saved.label)
    }

    @Test
    fun onSave_duplicate_showsSaveError() = runTest {
        repository.addPackage("1Z999AA10123456784", Carrier.UPS, "Existing")
        viewModel.onTrackingNumberChange("1Z999AA10123456784")

        viewModel.onSave()

        assertEquals("You're already tracking 1Z999AA10123456784", viewModel.uiState.value.saveError)
        assertNull(viewModel.uiState.value.savedPackageId)
    }
}
