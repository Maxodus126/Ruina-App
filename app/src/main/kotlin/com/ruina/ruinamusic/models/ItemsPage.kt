// ItemsPage.kt

package com.ruina.ruinamusic.models

import com.music.innertube.models.YTItem

data class ItemsPage(
    val items: List<YTItem>,
    val continuation: String?,
)
