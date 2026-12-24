package com.moroka.aeroxai

import android.media.Image
import android.os.SystemClock
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min

/**
 * Lightweight high-contrast region counter. This is experimental image analysis,
 * not a trained classifier for spikes, saws, or coins.
 */
object FrameAnalyzer {
    @Volatile var fps: Int = 0
        private set
    @Volatile var candidates: Int = 0
        private set
    private var lastTime = 0L
    private var frameCount = 0

    fun analyze(image: Image) {
        val now = SystemClock.elapsedRealtime()
        frameCount++
        if (lastTime == 0L) lastTime = now
        if (now - lastTime >= 1000L) {
            fps = frameCount
            frameCount = 0
            lastTime = now
        }

        val plane = image.planes.firstOrNull() ?: return
        val buffer: ByteBuffer = plane.buffer
        val cols = 64
        val rows = 36
        val mask = BooleanArray(cols * rows)
        for (gy in 0 until rows) {
            val y = min(image.height - 1, gy * image.height / rows)
            for (gx in 0 until cols) {
                val x = min(image.width - 1, gx * image.width / cols)
                val index = y * plane.rowStride + x * plane.pixelStride
                if (index + 2 >= buffer.limit()) continue
                val r = buffer.get(index).toInt() and 255
                val g = buffer.get(index + 1).toInt() and 255
                val b = buffer.get(index + 2).toInt() and 255
                val high = max(r, max(g, b))
                val low = min(r, min(g, b))
                mask[gy * cols + gx] = (high - low > 65 && high > 135) || (high > 238 && low > 190)
            }
        }

        val visited = BooleanArray(mask.size)
        val queue = IntArray(mask.size)
        var count = 0
        for (i in mask.indices) {
            if (!mask[i] || visited[i]) continue
            var head = 0
            var tail = 0
            var area = 0
            queue[tail++] = i
            visited[i] = true
            while (head < tail) {
                val p = queue[head++]
                area++
                val x = p % cols
                val y = p / cols
                val left = if (x > 0) p - 1 else -1
                val right = if (x < cols - 1) p + 1 else -1
                val up = if (y > 0) p - cols else -1
                val down = if (y < rows - 1) p + cols else -1
                val neighbors = intArrayOf(left, right, up, down)
                for (n in neighbors) {
                    if (n >= 0 && mask[n] && !visited[n]) {
                        visited[n] = true
                        queue[tail++] = n
                    }
                }
            }
            if (area in 2..70) count++
        }
        candidates = count
    }
}