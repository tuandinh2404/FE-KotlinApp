package com.example.chumm.features.posts

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.media3.common.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CustomViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
): ViewModel() {
    companion object {
        private const val UNIQUE_GALLERY_VM_SELECTION_KEY = "com.example.diaryday.CustomViewModel.SelectedUris.Persistent"
    }

    val selectedurisGallery: StateFlow<List<Uri>> =
        savedStateHandle.getStateFlow(UNIQUE_GALLERY_VM_SELECTION_KEY, emptyList<Uri>())


    init {
        // Sử dụng tag thống nhất cho ViewModel này, ví dụ "CustomVM_Lifecycle"
        // và dùng android.util.Log nếu các log khác của bạn cũng dùng nó.
        // Tạm thời tôi sẽ dùng Log của media3 như bạn đã import.
        Log.d("CustomVM_Lifecycle", "ViewModel Initialized or Re-created.")
        Log.d("CustomVM_Lifecycle", "Initial value from SSH for key '$UNIQUE_GALLERY_VM_SELECTION_KEY': ${savedStateHandle.get<List<Uri>>(UNIQUE_GALLERY_VM_SELECTION_KEY)}")
        Log.d("CustomVM_Lifecycle", "Initial selectedurisGallery.value: ${selectedurisGallery.value}")
    }

    fun toggleUriSelectionGallery(uri: Uri) {
        val current = selectedurisGallery.value.toMutableList()
        if (current.contains(uri)) {
            current.remove(uri)
        } else {
            current.add(uri)
        }
        savedStateHandle[UNIQUE_GALLERY_VM_SELECTION_KEY] = current
    }
    fun clearUrisGallery() {
        Log.d("CustomVM_Clear", "Clearing URIs. Current before clear: ${selectedurisGallery.value}")
        savedStateHandle[UNIQUE_GALLERY_VM_SELECTION_KEY] = emptyList<Uri>()
    }
    fun getFinalSelection(): List<Uri> {
        val selection = selectedurisGallery.value
        Log.d("CustomVM_FinalSelection", "getFinalSelection called. Returning: $selection")
        return selection
    }

}