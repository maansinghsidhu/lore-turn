package com.northfield.loreturn.domain.engine

/**
 * Pure-Kotlin Version-2 QR Code (25x25) matrix encoder with Reed-Solomon ECC (Byte mode, Level L)
 * for embedding scannable live turn-order payloads into the Player-View Turn Banner PNG.
 */
object QrMatrixEncoder {

    private const val SIZE = 25
    private const val DATA_CODEWORDS = 34
    private const val ECC_CODEWORDS = 10

    fun encode(payload: String): Array<BooleanArray> {
        val bytes = payload.encodeToByteArray().take(32)
        val data = buildDataCodewords(bytes)
        val ecc = computeReedSolomon(data, ECC_CODEWORDS)
        val allBits = buildBitStream(data + ecc)

        val grid = Array(SIZE) { BooleanArray(SIZE) }
        val reserved = Array(SIZE) { BooleanArray(SIZE) }

        placeFinderPattern(grid, reserved, 0, 0)
        placeFinderPattern(grid, reserved, SIZE - 7, 0)
        placeFinderPattern(grid, reserved, 0, SIZE - 7)
        placeAlignmentPattern(grid, reserved, 18, 18)
        placeTimingAndDarkModule(grid, reserved)

        placeDataBits(grid, reserved, allBits)
        applyMask0(grid, reserved)
        placeFormatInfo(grid)

        return grid
    }

    private fun buildDataCodewords(payloadBytes: List<Byte>): IntArray {
        val bits = ArrayList<Int>(DATA_CODEWORDS * 8)
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }
        // Byte mode indicator (0100) + 8-bit char count
        pushBits(0b0100, 4)
        pushBits(payloadBytes.size, 8)
        payloadBytes.forEach { pushBits(it.toInt() and 0xFF, 8) }
        // Terminator up to 4 zeros
        val maxBits = DATA_CODEWORDS * 8
        repeat(minOf(4, maxBits - bits.size)) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)
        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (bits.size < maxBits) {
            pushBits(padBytes[padIdx % 2], 8)
            padIdx++
        }
        return IntArray(DATA_CODEWORDS) { i ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[i * 8 + b]
            }
            v
        }
    }

    private fun buildBitStream(codewords: IntArray): BooleanArray {
        val total = codewords.size * 8 + 7
        val out = BooleanArray(total)
        var idx = 0
        for (cw in codewords) {
            for (b in 7 downTo 0) {
                out[idx++] = ((cw ushr b) and 1) == 1
            }
        }
        return out
    }

    private fun computeReedSolomon(data: IntArray, eccCount: Int): IntArray {
        val gen = rsGeneratorPoly(eccCount)
        val res = IntArray(eccCount)
        for (d in data) {
            val factor = d xor res[0]
            System.arraycopy(res, 1, res, 0, eccCount - 1)
            res[eccCount - 1] = 0
            if (factor != 0) {
                for (i in 0 until eccCount) {
                    res[i] = res[i] xor gfMul(gen[i + 1], factor)
                }
            }
        }
        return res
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = gfExp(i)
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun gfExp(power: Int): Int {
        var x = 1
        repeat(power) {
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        return x
    }

    private fun gfMul(a: Int, b: Int): Int {
        var x = a
        var y = b
        var res = 0
        while (y > 0) {
            if ((y and 1) != 0) res = res xor x
            y = y ushr 1
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        return res
    }

    private fun placeFinderPattern(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
        top: Int,
        left: Int,
    ) {
        for (dy in -1..7) {
            for (dx in -1..7) {
                val r = top + dy
                val c = left + dx
                if (r !in 0 until SIZE || c !in 0 until SIZE) continue
                reserved[r][c] = true
                val dark = dy in 0..6 && dx in 0..6 && (
                    dy == 0 || dy == 6 || dx == 0 || dx == 6 || (dy in 2..4 && dx in 2..4)
                    )
                grid[r][c] = dark
            }
        }
    }

    private fun placeAlignmentPattern(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
        centerR: Int,
        centerC: Int,
    ) {
        for (dy in -2..2) {
            for (dx in -2..2) {
                val r = centerR + dy
                val c = centerC + dx
                reserved[r][c] = true
                grid[r][c] = kotlin.math.max(kotlin.math.abs(dy), kotlin.math.abs(dx)) != 1
            }
        }
    }

    private fun placeTimingAndDarkModule(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
    ) {
        for (i in 8 until SIZE - 8) {
            val dark = i % 2 == 0
            reserved[6][i] = true
            grid[6][i] = dark
            reserved[i][6] = true
            grid[i][6] = dark
        }
        reserved[SIZE - 8][8] = true
        grid[SIZE - 8][8] = true
        for (i in 0..8) {
            if (i != 6) {
                reserved[8][i] = true
                reserved[i][8] = true
            }
        }
        for (i in SIZE - 8 until SIZE) {
            reserved[8][i] = true
            reserved[i][8] = true
        }
    }

    private fun placeDataBits(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
        bits: BooleanArray,
    ) {
        var bitIdx = 0
        var col = SIZE - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col--
            val rows = if (upward) (SIZE - 1 downTo 0) else (0 until SIZE)
            for (row in rows) {
                bitIdx = fillRowPair(grid, reserved, row, col, bits, bitIdx)
            }
            col -= 2
            upward = !upward
        }
    }

    private fun fillRowPair(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
        row: Int,
        col: Int,
        bits: BooleanArray,
        startIdx: Int,
    ): Int {
        var idx = startIdx
        for (dx in 0..1) {
            val c = col - dx
            if (!reserved[row][c]) {
                grid[row][c] = if (idx < bits.size) bits[idx++] else false
            }
        }
        return idx
    }

    private fun applyMask0(
        grid: Array<BooleanArray>,
        reserved: Array<BooleanArray>,
    ) {
        for (r in 0 until SIZE) {
            for (c in 0 until SIZE) {
                if (!reserved[r][c] && (r + c) % 2 == 0) {
                    grid[r][c] = !grid[r][c]
                }
            }
        }
    }

    private fun placeFormatInfo(grid: Array<BooleanArray>) {
        // Error correction level L (01), Mask 0 (000) -> precomputed BCH + mask = 0x77C4 (15 bits MSB..LSB)
        val formatBits = 0b111011111000100
        for (i in 0 until 15) {
            val bit = ((formatBits ushr (14 - i)) and 1) == 1
            if (i < 6) {
                grid[8][i] = bit
            } else if (i < 8) {
                grid[8][i + 1] = bit
            } else {
                grid[SIZE - 15 + i][8] = bit
            }

            if (i < 8) {
                grid[SIZE - 1 - i][8] = bit
            } else if (i < 9) {
                grid[8 - (i - 8) - 1][8] = bit
            } else {
                grid[8][14 - i] = bit
            }
        }
        // Fix exact bit 7 & 8 positions cleanly
        grid[7][8] = ((formatBits ushr 6) and 1) == 1
        grid[8][8] = ((formatBits ushr 7) and 1) == 1
        grid[8][7] = ((formatBits ushr 8) and 1) == 1
    }
}
