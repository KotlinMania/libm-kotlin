// port-lint: tests libm_helper.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.libmhelper

import io.github.kotlinmania.libm.math.cos.cos
import io.github.kotlinmania.libm.math.cosf.cosf
import io.github.kotlinmania.libm.math.sin.sin
import io.github.kotlinmania.libm.math.sinf.sinf
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LibmHelperTest {
    @Test
    fun testOverloadedF32AndF64Dispatch() {
        val piF32 = 3.1415927f
        val piF64 = 3.141592653589793

        assertEquals(cosf(0.0f), Libm.cos(0.0f))
        assertEquals(sinf(piF32), Libm.sin(piF32))
        assertEquals(cos(0.0), Libm.cos(0.0))
        assertEquals(sin(piF64), Libm.sin(piF64))

        assertEquals(5.0, Libm.hypot(3.0, 4.0))
        assertEquals(5.0f, Libm.hypot(3.0f, 4.0f))
        assertEquals(24.0, Libm.tgamma(5.0))
    }

    @Test
    fun testStructuredTupleReturns() {
        val frexpRes = Libm.frexp(12.0)
        assertEquals(0.75, frexpRes.significand)
        assertEquals(4, frexpRes.exponent)

        val modfRes = Libm.modf(3.25)
        assertEquals(0.25, modfRes.fractional)
        assertEquals(3.0, modfRes.integral)

        val remquoRes = Libm.remquo(10.0, 3.0)
        assertEquals(1.0, remquoRes.remainder)
        assertEquals(3, remquoRes.quotient)

        val sincosRes = Libm.sincos(0.0)
        assertEquals(0.0, sincosRes.sin)
        assertEquals(1.0, sincosRes.cos)

        val lgammaRes = Libm.lgammaR(5.0)
        assertEquals(1, lgammaRes.sign)
        assertTrue(abs(lgammaRes.value - Libm.log(24.0)) < 1e-12)
    }

    @Test
    fun testF16AndF128Overloads() {
        val h = F16.fromFloat(9.0f)
        assertEquals(F16.fromFloat(3.0f), Libm.sqrt(h))
        assertEquals(F16.fromFloat(2.0f), Libm.ceil(F16.fromFloat(1.25f)))

        val q = F128.fromDouble(16.0)
        assertEquals(F128.fromDouble(4.0), Libm.sqrt(q))
        assertEquals(F128.fromDouble(2.0), Libm.ceil(F128.fromDouble(1.25)))
    }
}
