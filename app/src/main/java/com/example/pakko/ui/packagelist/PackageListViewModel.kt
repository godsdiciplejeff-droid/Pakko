package com.example.pakko.ui.packagelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.PackageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PackageListViewModel @Inject constructor(
    private val repository: PackageRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PackageListUiState> =
        combine(repository.observePackages(), isRefreshing, errorMessage) { packages, refreshing, error ->
            PackageListUiState.Success(packages, refreshing, error) as PackageListUiState
        }
            .catch { emit(PackageListUiState.Error(it.message ?: "Couldn't load packages")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PackageListUiState.Loading)

    fun onRefresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                repository.refreshAll()
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Refresh failed"
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onErrorShown() = errorMessage.update { null }
}
