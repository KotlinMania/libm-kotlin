// port-lint: tests math/atan.rs
package io.github.kotlinmania.libm.math.atan

import io.github.kotlinmania.libm.math.sqrt.sqrt
import kotlin.math.PI
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AtanInlineTests {
    @Test
    fun sanityCheck() {
        val fracPi6 = PI / 6.0
        val fracPi4 = PI / 4.0
        val fracPi3 = PI / 3.0
        val s3 = sqrt(3.0)
        val cases =
            listOf(
                Pair(s3 / 3.0, fracPi6),
                Pair(1.0, fracPi4),
                Pair(s3, fracPi3),
                Pair(-s3 / 3.0, -fracPi6),
                Pair(-1.0, -fracPi4),
                Pair(-s3, -fracPi3),
            )
        for ((input, answer) in cases) {
            assertTrue(
                abs((atan(input) - answer) / answer) < 1e-5,
                "atan($input) = $answer, actual: ${atan(input)}",
            )
        }
    }

    @Test
    fun zero() {
        assertEquals(0.0, atan(0.0))
    }

    @Test
    fun infinity() {
        assertEquals(PI / 2.0, atan(Double.POSITIVE_INFINITY))
    }

    @Test
    fun minusInfinity() {
        assertEquals(-PI / 2.0, atan(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun nan() {
        assertTrue(atan(Double.NaN).isNaN())
    }
}
