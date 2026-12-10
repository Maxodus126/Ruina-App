// YouTubeBrowseViewModel.kt

package com.ruina.ruinamusic.viewmodels

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.innertube.YouTube
import com.music.innertube.pages.BrowseResult
import com.ruina.ruinamusic.constants.HideExplicitKey
import com.ruina.ruinamusic.constants.HideVideoSongsKey
import com.ruina.ruinamusic.constants.HideYoutubeShortsKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get
import com.ruina.ruinamusic.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class YouTubeBrowseViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val browseId = savedStateHandle.get<String>("browseId")
    private val params = savedStateHandle.get<String>("params")

    val result = MutableStateFlow<BrowseResult?>(null)

    init {
        viewModelScope.launch {
            val id = browseId?.takeIf { it.isNotBlank() }
            if (id == null) {
                result.value = BrowseResult(title = null, items = emptyList())
                return@launch
            }
            val hideExplicit = context.dataStore.get(HideExplicitKey, false)
            val hideVideoSongs = context.dataStore.get(HideVideoSongsKey, false)
            val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, true)
            YouTube
                .browse(id, params)
                .onSuccess {
                    result.value = it
                        .filterExplicit(hideExplicit)
                        .filterVideoSongs(hideVideoSongs)
                        .filterYoutubeShorts(hideYoutubeShorts)
                }.onFailure {
                    reportException(it)
                    result.value = BrowseResult(title = null, items = emptyList())
                }
        }
    }
}
