package dev.bluzz.motion

/**
 * A platform-independent description of a timed motion.
 *
 * This model does not apply animations by itself. An Android or Compose
 * adapter can consume these values in a later implementation.
 */
data class MotionSpec(
    val durationMs: Long,
    val easing: Easing,
) {
    init {
        require(durationMs > 0L) { "durationMs must be greater than zero" }
    }
}

/** Maps a normalized input in [0, 1] to an interpolated output. */
fun interface Easing {
    fun transform(input: Float): Float
}

/**
 * Cubic Bézier easing curve with fixed endpoints (0, 0) and (1, 1).
 *
 * The x control points are constrained to [0, 1], ensuring the curve can
 * be evaluated as a timing function.
 */
data class CubicBezier(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
) : Easing {
    init {
        require(x1 in 0f..1f) { "x1 must be between 0 and 1" }
        require(x2 in 0f..1f) { "x2 must be between 0 and 1" }
    }

    override fun transform(input: Float): Float {
        require(input.isFinite()) { "input must be finite" }

        val x = input.coerceIn(0f, 1f)
        if (x == 0f || x == 1f) return x

        // Find the curve parameter whose x-coordinate matches the input.
        var low = 0f
        var high = 1f
        repeat(20) {
            val t = (low + high) / 2f
            if (sample(t, x1) < x) low = t else high = t
        }

        return sample((low + high) / 2f, y1)
    }

    private fun sample(t: Float, firstControl: Float): Float {
        val oneMinusT = 1f - t
        return 3f * oneMinusT * oneMinusT * t * firstControl +
            3f * oneMinusT * t * t * secondControl(firstControl) +
            t * t * t
    }

    private fun secondControl(firstControl: Float): Float =
        if (firstControl == x1) x2 else y2
}

/** Initial Bluzz motion design tokens. Values are provisional. */
object BluzzMotion {
    val STANDARD = MotionSpec(
        durationMs = 350L,
        easing = CubicBezier(0.20f, 0.00f, 0.00f, 1.00f),
    )

    val EMPHASIZED = MotionSpec(
        durationMs = 500L,
        easing = CubicBezier(0.20f, 0.00f, 0.00f, 1.00f),
    )

    val QUICK = MotionSpec(
        durationMs = 220L,
        easing = CubicBezier(0.30f, 0.00f, 0.70f, 1.00f),
    )
}
