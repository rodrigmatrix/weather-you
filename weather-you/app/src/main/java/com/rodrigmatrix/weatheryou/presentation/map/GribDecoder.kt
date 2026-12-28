package com.rodrigmatrix.weatheryou.presentation.map

import java.io.IOException
import kotlin.math.pow

/** Worldwide values from north to south, each row starting at the prime meridian and going east. */
internal class GribGrid(val columns: Int, val rows: Int, val values: FloatArray)

/**
 * Reads one GRIB2 message the way NOAA packs its forecasts: a regular latitude and longitude grid with
 * complex packing and spatial differencing (data template 5.3). Anything else is rejected.
 */
internal object GribDecoder {
    private const val FIRST_SECTION = 16
    private const val SUPPORTED_PACKING = 3

    fun decode(message: ByteArray): GribGrid = try {
        decodeSections(message)
    } catch (error: IndexOutOfBoundsException) {
        throw IOException("Incomplete forecast file", error)
    }

    private fun decodeSections(message: ByteArray): GribGrid {
        check(message.size > FIRST_SECTION && message.decodeToString(0, 4) == "GRIB") { "Not a GRIB file" }
        var columns = 0
        var rows = 0
        var packing = -1
        var offset = FIRST_SECTION
        while (message.decodeToString(offset, offset + 4) != "7777") {
            val length = message.int(offset)
            check(length > 4) { "Broken section" }
            when (message[offset + 4].toInt()) {
                3 -> {
                    check(message.short(offset + 12) == 0) { "Unsupported grid" }
                    columns = message.int(offset + 30)
                    rows = message.int(offset + 34)
                    check(message[offset + 71].toInt() == 0) { "Unsupported scan order" }
                    check(columns in 2..MAX_SIDE && rows in 2..MAX_SIDE) { "Unexpected grid size" }
                }
                5 -> {
                    check(message.short(offset + 9) == SUPPORTED_PACKING) { "Unsupported packing" }
                    check(message.int(offset + 5) == columns * rows) { "Unexpected value count" }
                    packing = offset
                }
                6 -> check(message[offset + 5].toInt() == -1) { "Unsupported bitmap" }
                7 -> {
                    check(packing >= 0) { "Missing packing section" }
                    return GribGrid(columns, rows, unpack(message, packing, offset + 5, columns * rows))
                }
            }
            offset += length
        }
        throw IOException("No values in forecast file")
    }

    private fun unpack(message: ByteArray, packing: Int, data: Int, count: Int): FloatArray {
        val reference = Float.fromBits(message.int(packing + 11)).toDouble()
        val binaryScale = 2.0.pow(message.signed(packing + 15, 2))
        val decimalScale = 10.0.pow(-message.signed(packing + 17, 2))
        val referenceBits = message[packing + 19].toInt()
        check(message[packing + 22].toInt() == 0) { "Unsupported missing values" }
        val groups = message.int(packing + 31)
        val widthReference = message[packing + 35].toInt() and 0xFF
        val widthBits = message[packing + 36].toInt()
        val lengthReference = message.int(packing + 37)
        val lengthStep = message[packing + 41].toInt() and 0xFF
        val lastLength = message.int(packing + 42)
        val lengthBits = message[packing + 46].toInt()
        val order = message[packing + 47].toInt()
        val extraBytes = message[packing + 48].toInt()
        check(groups in 1..count && order in 1..2) { "Unsupported differencing" }

        val first = message.signed(data, extraBytes)
        val second = if (order == 2) message.signed(data + extraBytes, extraBytes) else 0
        val smallest = message.signed(data + extraBytes * order, extraBytes)
        val bits = BitReader(message, data + extraBytes * (order + 1))
        val references = IntArray(groups) { bits.read(referenceBits) }
        bits.alignToByte()
        val widths = IntArray(groups) { widthReference + bits.read(widthBits) }
        bits.alignToByte()
        val lengths = IntArray(groups) { lengthReference + bits.read(lengthBits) * lengthStep }
        lengths[groups - 1] = lastLength
        bits.alignToByte()

        val result = FloatArray(count)
        var index = 0
        var previous = 0
        var beforePrevious = 0
        for (group in 0 until groups) {
            repeat(lengths[group]) {
                val difference = references[group] + bits.read(widths[group]) + smallest
                val value = when {
                    index == 0 -> first
                    index == 1 && order == 2 -> second
                    order == 2 -> difference + 2 * previous - beforePrevious
                    else -> difference + previous
                }
                result[index++] = ((reference + value * binaryScale) * decimalScale).toFloat()
                beforePrevious = previous
                previous = value
            }
        }
        check(index == count) { "Unexpected value count" }
        return result
    }

    private const val MAX_SIDE = 4000

    private fun check(condition: Boolean, message: () -> String) {
        if (!condition) throw IOException(message())
    }

    private fun ByteArray.unsigned(offset: Int, bytes: Int): Int =
        (0 until bytes).fold(0) { value, i -> value shl 8 or (this[offset + i].toInt() and 0xFF) }

    private fun ByteArray.int(offset: Int) = unsigned(offset, 4)

    private fun ByteArray.short(offset: Int) = unsigned(offset, 2)

    /** GRIB stores the sign in the first bit instead of using two's complement. */
    private fun ByteArray.signed(offset: Int, bytes: Int): Int {
        val value = unsigned(offset, bytes)
        val sign = 1 shl (bytes * 8 - 1)
        return if (value and sign != 0) -(value and sign.inv()) else value
    }

    private class BitReader(private val bytes: ByteArray, private var next: Int) {
        private var buffer = 0L
        private var available = 0

        fun read(count: Int): Int {
            if (count == 0) return 0
            while (available < count) {
                buffer = buffer shl 8 or (bytes[next++].toLong() and 0xFF)
                available += 8
            }
            available -= count
            return (buffer shr available and ((1L shl count) - 1)).toInt()
        }

        fun alignToByte() {
            available -= available % 8
        }
    }
}