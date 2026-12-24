package com.optik.cengkareng.core.utils

import android.graphics.Color
import java.util.Locale

data class AvatarPalette(
    val bgHex: String,
    val fgHex: String
) {
    val bgColor: Int get() = Color.parseColor(bgHex)
    val fgColor: Int get() = Color.parseColor(fgHex)
}

object AvatarHelper {

    private val PALETTES = listOf(
        AvatarPalette("#D8E9FF", "#1549A3"), // 0 ocean
        AvatarPalette("#C4F4E5", "#00614F"), // 1 jade
        AvatarPalette("#C8EFFF", "#075878"), // 2 sky
        AvatarPalette("#F9DCF6", "#8A236F"), // 3 berry
        AvatarPalette("#FFDCE8", "#A11E53"), // 4 rose
        AvatarPalette("#FFDFD2", "#963D1A")  // 5 peach
    )

    private val EMPTY_PALETTE = AvatarPalette("#EAF1FF", "#123BC1")

    fun getInitials(rawName: String?): String {
        val trimmed = rawName.orEmpty().trim().replace(Regex("\\s+"), " ")
        if (trimmed.isEmpty()) return "?"

        val words = trimmed.split(" ").filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(1).uppercase(Locale.ROOT)
            else -> (words.first().take(1) + words.last().take(1)).uppercase(Locale.ROOT)
        }
    }

    fun getPalette(rawName: String?): AvatarPalette {
        val trimmed = rawName.orEmpty().trim().replace(Regex("\\s+"), " ")
        if (trimmed.isEmpty()) return EMPTY_PALETTE

        val key = trimmed.lowercase(Locale.ROOT)
        val index = Math.floorMod(key.hashCode(), 6)
        return PALETTES[index]
    }
}
