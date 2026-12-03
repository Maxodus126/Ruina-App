// SimilarRecommendation.kt

package com.ruina.ruinamusic.models

import com.music.innertube.models.YTItem
import com.ruina.ruinamusic.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
)
