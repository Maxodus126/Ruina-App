// OnlineSearchViewModel.kt

package com.ruina.ruinamusic.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.innertube.YouTube
import com.music.innertube.models.filterExplicit
import com.music.innertube.models.filterVideoSongs
import com.music.innertube.models.filterYoutubeShorts
import com.music.innertube.pages.SearchSummaryPage
import com.ruina.ruinamusic.constants.HideExplicitKey
import com.ruina.ruinamusic.constants.HideVideoSongsKey
import com.ruina.ruinamusic.constants.HideYoutubeShortsKey
import com.ruina.ruinamusic.models.ItemsPage
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get
import com.ruina.ruinamusic.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnlineSearchViewModel
@Inject
constructor(
    @ApplicationContext val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    // navigation already decoded it, decoding again turned a typed + into a space
    val query = savedStateHandle.get<String>("query").orEmpty()
    val filter = MutableStateFlow<YouTube.SearchFilter?>(null)
    var summaryPage by mutableStateOf<SearchSummaryPage?>(null)
    var summaryFailed by mutableStateOf(false)
    val viewStateMap = mutableStateMapOf<String, ItemsPage?>()
    val failedFilters = mutableStateMapOf<String, Boolean>()

    init {
        viewModelScope.launch {
            filter.collect { activeFilter ->
                loadFilter(activeFilter)
            }
        }
    }

    fun retry() {
        val activeFilter = filter.value
        if (activeFilter == null) {
            summaryFailed = false
        } else {
            failedFilters[activeFilter.value] = false
        }
        viewModelScope.launch {
            loadFilter(activeFilter)
        }
    }

    private suspend fun loadFilter(activeFilter: YouTube.SearchFilter?) {
        if (activeFilter == null) {
            if (summaryPage == null && !summaryFailed) {
                YouTube
                    .searchSummary(query)
                    .onSuccess {
                        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
                        val hideVideoSongs = context.dataStore.get(HideVideoSongsKey, false)
                        val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, true)
                        summaryPage =
                            it.filterExplicit(
                                hideExplicit,
                            ).filterVideoSongs(hideVideoSongs).filterYoutubeShorts(hideYoutubeShorts).withoutRepeats()
                    }.onFailure {
                        reportException(it)
                        summaryFailed = true
                    }
            }
        } else {
            if (viewStateMap[activeFilter.value] == null && failedFilters[activeFilter.value] != true) {
                YouTube
                    .search(query, activeFilter)
                    .onSuccess { result ->
                        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
                        val hideVideoSongs = context.dataStore.get(HideVideoSongsKey, false)
                        val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, true)
                        viewStateMap[activeFilter.value] =
                            ItemsPage(
                                result.items
                                    .distinctBy { it.id }
                                    .filterExplicit(
                                        hideExplicit,
                                    )
                                    .filterVideoSongs(hideVideoSongs)
                                    .filterYoutubeShorts(hideYoutubeShorts),
                                result.continuation,
                            )
                    }.onFailure {
                        reportException(it)
                        failedFilters[activeFilter.value] = true
                    }
            }
        }
    }

    // youtube sometimes lists the same song twice in one section, and two rows with one key closed the app
    private fun SearchSummaryPage.withoutRepeats() =
        copy(summaries = summaries.map { section -> section.copy(items = section.items.distinctBy { it.id }) })

    fun loadMore() {
        val filter = filter.value?.value
        viewModelScope.launch {
            if (filter == null) return@launch
            val viewState = viewStateMap[filter] ?: return@launch
            val continuation = viewState.continuation
            if (continuation != null) {
                val searchResult =
                    YouTube.searchContinuation(continuation).getOrNull() ?: return@launch
                val hideExplicit = context.dataStore.get(HideExplicitKey, false)
                val hideVideoSongs = context.dataStore.get(HideVideoSongsKey, false)
                val hideYoutubeShorts = context.dataStore.get(HideYoutubeShortsKey, true)
                val newItems = searchResult.items
                    .filterExplicit(hideExplicit)
                    .filterVideoSongs(hideVideoSongs)
                    .filterYoutubeShorts(hideYoutubeShorts)
                viewStateMap[filter] = ItemsPage(
                    (viewState.items + newItems).distinctBy { it.id },
                    searchResult.continuation
                )
            }
        }
    }
}
