package com.example.pakko.ui.packagedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.ui.navigation.PackageDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PackageDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PackageRepository,
) : ViewModel() {

    private val packageId: Long = savedStateHandle.toRoute<PackageDetailRoute>().packageId

    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PackageDetailUiState> =
        combine(repository.observePackage(packageId), isRefreshing, errorMessage) { pkg, refreshing, error ->
            if (pkg == null) PackageDetailUiState.NotFound
            else PackageDetailUiState.Success(pkg, refreshing, error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PackageDetailUiState.Loading)

    fun onRefresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                repository.refresh(packageId)
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Refresh failed"
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onErrorShown() {
        errorMessage.value = null
    }

    fun onDelete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deletePackage(packageId)
            onDeleted()
        }
    }
}
