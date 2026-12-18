package com.example.medusablox.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * PoC placeholder for the QRIS code. It only looks like a QR and is not scannable.
 * The pattern is deterministic per [seed] (order number + amount).
 */
@Composable
fun MockQrCode(seed: String, modifier: Modifier = Modifier, size: Dp = 184.dp) {
    val n = 25
    val cells = remember(seed) {
        val rnd = Random(seed.hashCode())
        BooleanArray(n * n) { i ->
            val r = i / n
            val c = i % n
            finder(r, c, n) ?: (rnd.nextFloat() > 0.52f)
        }
    }
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(10.dp)
    ) {
        Canvas(Modifier.size(size - 20.dp)) {
            val cell = this.size.width / n
            for (i in cells.indices) {
                if (cells[i]) {
                    drawRect(
                        Color(0xFF0B0B0B),
                        topLeft = Offset((i % n) * cell, (i / n) * cell),
                        size = Size(cell + 0.5f, cell + 0.5f),
                    )
                }
            }
        }
    }
}

private fun finder(r: Int, c: Int, n: Int): Boolean? {
    val boxes = listOf(0 to 0, 0 to n - 7, n - 7 to 0)
    for ((r0, c0) in boxes) {
        if (r in r0 until r0 + 7 && c in c0 until c0 + 7) {
            val rr = r - r0
            val cc = c - c0
            return rr == 0 || rr == 6 || cc == 0 || cc == 6 || (rr in 2..4 && cc in 2..4)
        }
    }
    // quiet zone around finder patterns
    if ((r == 7 && (c <= 7 || c >= n - 8)) || (c == 7 && (r <= 7 || r >= n - 8)) ||
        (r == n - 8 && c <= 7) || (c == n - 8 && r <= 7)
    ) return false
    return null
}
