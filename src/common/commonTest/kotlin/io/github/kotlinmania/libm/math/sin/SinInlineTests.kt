// port-lint: tests math/sin.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.sin

import io.github.kotlinmania.libm.math.support.floattraits.f64FromBits
import kotlin.test.Test
import kotlin.test.assertEquals

class SinInlineTests {
    @Test
    fun testNearPi() {
        val x = f64FromBits(0x400921fb000FD5DDuL) // 3.141592026217707
        val sx = f64FromBits(0x3ea50d15ced1a4a2uL) // 6.273720864039205e-7
        assertEquals(sx, sin(x))
    }
}
