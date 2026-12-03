// DeezerLyricsProvider.kt

package com.ruina.ruinamusic.lyrics

import android.content.Context
import com.music.directlyrics.Deezer
import com.ruina.ruinamusic.constants.EnableDeezerKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get

object DeezerLyricsProvider : LyricsProvider {
    override val name = "Deezer"
    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableDeezerKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = Deezer.getLyrics(title, artist, duration)
}
