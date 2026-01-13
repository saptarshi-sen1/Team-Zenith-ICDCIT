package com.teamzenith.potholedetector.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamzenith.potholedetector.data.PotholeRepository
import com.teamzenith.potholedetector.data.local.PotholeReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitizenViewModel @Inject constructor(
    private val repository: PotholeRepository
) : ViewModel() {

    val reports: StateFlow<List<PotholeReport>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing

    fun refreshData() {
        viewModelScope.launch {
            _isSyncing.value = true
            repository.syncWithEsp32()
            _isSyncing.value = false
        }
    }
}
