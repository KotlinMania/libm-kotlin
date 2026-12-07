// port-lint: tests math/exp2.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.exp2

import io.github.kotlinmania.libm.math.support.floattraits.f64FromBits
import kotlin.test.Test
import kotlin.test.assertEquals

class Exp2InlineTests {
    @Test
    fun i0WrapTest() {
        val x = -3.0 / 256.0
        assertEquals(f64FromBits(0x3fefbdba3692d514uL), exp2(x))
    }
}
