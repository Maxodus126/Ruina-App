// QQMusicLyricsProvider.kt

package com.ruina.ruinamusic.lyrics

import android.content.Context
import com.music.directlyrics.QQMusic
import com.ruina.ruinamusic.constants.EnableQQMusicKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get

object QQMusicLyricsProvider : LyricsProvider {
    override val name = "QQMusic"
    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableQQMusicKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = QQMusic.getLyrics(title, artist, duration)
}
