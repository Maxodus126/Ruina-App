// NetEaseLyricsProvider.kt

package com.ruina.ruinamusic.lyrics

import android.content.Context
import com.music.directlyrics.NetEase
import com.ruina.ruinamusic.constants.EnableNetEaseKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get

object NetEaseLyricsProvider : LyricsProvider {
    override val name = "NetEase"
    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableNetEaseKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = NetEase.getLyrics(title, artist, duration)
}
