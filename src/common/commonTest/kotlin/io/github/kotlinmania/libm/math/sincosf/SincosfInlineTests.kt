// port-lint: tests math/sincosf.rs
package io.github.kotlinmania.libm.math.sincosf

import kotlin.math.PI
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

private const val TOLERANCE: Float = 1e-6f

class SincosfInlineTests {
    @Test
    fun rotationalSymmetry() {
        val piF32 = PI.toFloat()
        val nCount = 24
        for (n in 0 until nCount) {
            val theta = 2.0f * piF32 * n.toFloat() / nCount.toFloat()
            val (s, c) = sincosf(theta)
            val (sPlus, cPlus) = sincosf(theta + 2.0f * piF32)
            val (sMinus, cMinus) = sincosf(theta - 2.0f * piF32)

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
