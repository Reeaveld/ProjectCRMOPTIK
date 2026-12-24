package com.optik.cengkareng.core.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarHelperTest {

    @Test
    fun `test Rina Wijaya whitespace normalization and consistency`() {
        val name1 = "Rina Wijaya"
        val name2 = "  RINA   WIJAYA  "
        val name3 = "rina wijaya"

        assertEquals("RW", AvatarHelper.getInitials(name1))
        assertEquals("RW", AvatarHelper.getInitials(name2))
        assertEquals("RW", AvatarHelper.getInitials(name3))

        val p1 = AvatarHelper.getPalette(name1)
        val p2 = AvatarHelper.getPalette(name2)
        val p3 = AvatarHelper.getPalette(name3)

        assertEquals(p1, p2)
        assertEquals(p2, p3)
        assertEquals("#C4F4E5", p1.bgHex) // 1 jade
        assertEquals("#00614F", p1.fgHex)
    }

    @Test
    fun `test Santi Lestari yields SL and peach palette`() {
        assertEquals("SL", AvatarHelper.getInitials("Santi Lestari"))
        val p = AvatarHelper.getPalette("Santi Lestari")
        assertEquals("#FFDFD2", p.bgHex) // 5 peach
        assertEquals("#963D1A", p.fgHex)
    }

    @Test
    fun `test Bayu Santoso yields BS and rose palette`() {
        assertEquals("BS", AvatarHelper.getInitials("Bayu Santoso"))
        val p = AvatarHelper.getPalette("Bayu Santoso")
        assertEquals("#FFDCE8", p.bgHex) // 4 rose
        assertEquals("#A11E53", p.fgHex)
    }

    @Test
    fun `test Dimas Putra yields DP and ocean palette`() {
        assertEquals("DP", AvatarHelper.getInitials("Dimas Putra"))
        val p = AvatarHelper.getPalette("Dimas Putra")
        assertEquals("#D8E9FF", p.bgHex) // 0 ocean
        assertEquals("#1549A3", p.fgHex)
    }

    @Test
    fun `test Ayu Pratiwi yields AP and berry palette`() {
        assertEquals("AP", AvatarHelper.getInitials("Ayu Pratiwi"))
        val p = AvatarHelper.getPalette("Ayu Pratiwi")
        assertEquals("#F9DCF6", p.bgHex) // 3 berry
        assertEquals("#8A236F", p.fgHex)
    }

    @Test
    fun `test Indra Purnama yields IP and sky palette`() {
        assertEquals("IP", AvatarHelper.getInitials("Indra Purnama"))
        val p = AvatarHelper.getPalette("Indra Purnama")
        assertEquals("#C8EFFF", p.bgHex) // 2 sky
        assertEquals("#075878", p.fgHex)
    }

    @Test
    fun `test empty and blank names fallback to question mark`() {
        assertEquals("?", AvatarHelper.getInitials(""))
        assertEquals("?", AvatarHelper.getInitials("   "))
        assertEquals("?", AvatarHelper.getInitials(null))

        val p = AvatarHelper.getPalette(null)
        assertEquals("#EAF1FF", p.bgHex)
        assertEquals("#123BC1", p.fgHex)
    }
}
