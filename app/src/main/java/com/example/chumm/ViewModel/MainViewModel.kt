package com.example.chumm.ViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@HiltViewModel
class MainViewModel @Inject constructor(

): ViewModel() {
    var isLoading by mutableStateOf(true)
        private set

    init {
        viewModelScope.launch {
            delay(2000)
            isLoading = false
        }
    }

}