// port-lint: tests math/sincos.rs
package io.github.kotlinmania.libm.math.sincos

import kotlin.math.PI
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

private const val TOLERANCE: Double = 1e-6

class SincosInlineTests {
    @Test
    fun withPi() {
        val (s, c) = sincos(PI)
        assertTrue(
            abs(s - 0.0) < TOLERANCE,
            "|$s - 0.0| = ${abs(s - 0.0)} >= $TOLERANCE",
        )
        assertTrue(
            abs(c + 1.0) < TOLERANCE,
            "|$c + 1.0| = ${abs(c + 1.0)} >= $TOLERANCE",
        )
    }

    @Test
    fun rotationalSymmetry() {
        val nCount = 24
        for (n in 0 until nCount) {
            val theta = 2.0 * PI * n.toDouble() / nCount.toDouble()
            val (s, c) = sincos(theta)
            val (sPlus, cPlus) = sincos(theta + 2.0 * PI)
            val (sMinus, cMinus) = sincos(theta - 2.0 * PI)

            assertTrue(
                abs(s - sPlus) < TOLERANCE,
                "|$s - $sPlus| = ${abs(s - sPlus)} >= $TOLERANCE",
            )
            assertTrue(
                abs(s - sMinus) < TOLERANCE,
                "|$s - $sMinus| = ${abs(s - sMinus)} >= $TOLERANCE",
            )
            assertTrue(
                abs(c - cPlus) < TOLERANCE,
                "|$c - $cPlus| = ${abs(c - cPlus)} >= $TOLERANCE",
            )
            assertTrue(
                abs(c - cMinus) < TOLERANCE,
                "|$c - $cMinus| = ${abs(c - cMinus)} >= $TOLERANCE",
            )
        }
    }
}
