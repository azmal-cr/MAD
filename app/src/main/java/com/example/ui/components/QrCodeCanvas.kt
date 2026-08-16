package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricIndigo
import java.security.MessageDigest
import kotlin.random.Random

/**
 * Renders a crisp, deterministic QR Code pattern canvas for UPI payment and digital event passes.
 */
@Composable
fun QrCodeCanvas(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    moduleColor: Color = Color.Black,
    backgroundColor: Color = Color.White,
    showCenterLogo: Boolean = true
) {
    val matrix = remember(data) {
        generateQrMatrix(data, 25)
    }

    Box(
        modifier = modifier
            .size(size)
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val n = matrix.size
            val cellSize = this.size.width / n

            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        // Draw rounded module for modern aesthetic
                        drawRoundRect(
                            color = moduleColor,
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize * 0.95f, cellSize * 0.95f),
                            cornerRadius = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
                        )
                    }
                }
            }
        }

        if (showCenterLogo) {
            Box(
                modifier = Modifier
                    .size(size * 0.22f)
                    .background(backgroundColor, RoundedCornerShape(8.dp))
                    .padding(3.dp)
                    .background(ElectricIndigo, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ConfirmationNumber,
                    contentDescription = "EventHub Pass",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.12f)
                )
            }
        }
    }
}

/**
 * Generates a 2D Boolean grid resembling a valid QR matrix with authentic corner finder patterns.
 */
private fun generateQrMatrix(data: String, n: Int = 25): Array<BooleanArray> {
    val matrix = Array(n) { BooleanArray(n) { false } }

    // 1. Draw standard Finder Patterns at (0,0), (0, n-7), (n-7, 0)
    fun drawFinder(r0: Int, c0: Int) {
        for (r in 0..6) {
            for (c in 0..6) {
                val isOuter = (r == 0 || r == 6 || c == 0 || c == 6)
                val isInner = (r in 2..4 && c in 2..4)
                matrix[r0 + r][c0 + c] = isOuter || isInner
            }
        }
    }

    drawFinder(0, 0)
    drawFinder(0, n - 7)
    drawFinder(n - 7, 0)

    // 2. Timing patterns
    for (i in 7 until n - 7) {
        matrix[6][i] = (i % 2 == 0)
        matrix[i][6] = (i % 2 == 0)
    }

    // 3. Deterministic hash-based data fill
    val seed = data.hashCode().toLong() xor 0x5DEECE66DL
    val rng = Random(seed)
    val md5Bytes = MessageDigest.getInstance("MD5").digest(data.toByteArray())

    var byteIdx = 0
    for (r in 0 until n) {
        for (c in 0 until n) {
            // Skip finder zones & quiet borders
            val inFinder1 = (r <= 7 && c <= 7)
            val inFinder2 = (r <= 7 && c >= n - 8)
            val inFinder3 = (r >= n - 8 && c <= 7)
            val inCenterLogo = (r in (n / 2 - 2)..(n / 2 + 2) && c in (n / 2 - 2)..(n / 2 + 2))

            if (!inFinder1 && !inFinder2 && !inFinder3 && !inCenterLogo && r != 6 && c != 6) {
                val byteVal = md5Bytes[byteIdx % md5Bytes.size].toInt()
                val bitVal = (byteVal shr ((r + c) % 8)) and 1
                matrix[r][c] = (bitVal == 1) xor (rng.nextFloat() > 0.45f)
                byteIdx++
            }
        }
    }

    return matrix
}
