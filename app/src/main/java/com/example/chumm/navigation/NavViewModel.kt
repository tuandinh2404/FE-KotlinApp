package com.example.chumm.navigation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class NavViewModel @Inject constructor(

) : ViewModel() {
//    val mainbackStack = mutableStateListOf<Any>(Splass)
//
//    val bottomBarBackStack = mutableStateOf(BottomBarBackStack<Any>(Feed))

    private val _galleryResultChannel = Channel<List<Uri>>(Channel.BUFFERED)
    val galleryResultFlow = _galleryResultChannel.receiveAsFlow()

    fun submitGalleryResultFromCustomGallery(uris: List<Uri>) {
        viewModelScope.launch {
            _galleryResultChannel.send(uris)
            android.util.Log.d("NavViewModel", "Đã gửi kết quả gallery qua channel: $uris")
        }
    }

    private val _bottomBarOffset = MutableStateFlow(0f)
    val bottomBarOffset: StateFlow<Float> = _bottomBarOffset

    private val _bottomBarHeight = MutableStateFlow(0f)
    val bottomBarHeight: StateFlow<Float> = _bottomBarHeight

    fun setShowBottomBar(show: Float) {
        _bottomBarOffset.value = show
    }

    fun setShowBottomBarHeight(height: Float) {
        _bottomBarHeight.value = height
    }


}