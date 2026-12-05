package org.muslim.app.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import org.muslim.app.core.common.design.GlassTintOption

class GlassTintLabelTest {
    @Test
    fun `every glass tint has a distinct label`() {
        val labels = GlassTintOption.entries.map(GlassTintOption::labelRes)

        assertEquals(24, labels.size)
        assertEquals(labels.size, labels.toSet().size)
    }
}
