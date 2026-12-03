// YouLyPlusLyricsProvider.kt

package com.ruina.ruinamusic.lyrics

import android.content.Context
import com.music.youlyplus.YouLyPlus
import com.ruina.ruinamusic.constants.EnableYouLyPlusKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.get

object YouLyPlusLyricsProvider : LyricsProvider {
    override val name = "YouLyPlus"

    override fun isEnabled(context: Context): Boolean =
        context.dataStore[EnableYouLyPlusKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = YouLyPlus.getLyrics(title, artist, duration, album, id)

    override suspend fun getAllLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
        callback: (String) -> Unit,
    ) {
        YouLyPlus.getAllLyrics(title, artist, duration, album, id, null, callback)
    }
}
