package com.rodrigmatrix.weatheryou.home.presentation.home

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.MetricsColumnMinPaneWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListPaneProportionsTest {

    private fun weatherWidth(width: Dp, proportion: Float) = (width - 24.dp) * (1f - proportion)

    @Test
    fun `an 11 inch tablet rests with two weather columns`() {
        val proportions = listPaneProportions(980.dp)
        assertTrue(weatherWidth(980.dp, proportions.default) >= MetricsColumnMinPaneWidth)
        assertEquals(listOf(proportions.default, 0.55f), proportions.all)
    }

    @Test
    fun `a wide window keeps its list and has two weather columns`() {
        val proportions = listPaneProportions(1184.dp)
        assertEquals(0.28f, proportions.default)
        assertTrue(weatherWidth(1184.dp, proportions.default) >= MetricsColumnMinPaneWidth)
    }

    @Test
    fun `a slightly narrow window can be dragged to two columns`() {
        val proportions = listPaneProportions(920.dp)
        assertEquals(0.35f, proportions.default)
        assertTrue(weatherWidth(920.dp, proportions.all.first()) >= MetricsColumnMinPaneWidth)
    }

    @Test
    fun `a portrait tablet and a foldable keep one weather column`() {
        listOf(577.dp, 704.dp, 745.dp).forEach {
            assertEquals(listOf(0.35f, 0.55f), listPaneProportions(it).all)
        }
    }
}
