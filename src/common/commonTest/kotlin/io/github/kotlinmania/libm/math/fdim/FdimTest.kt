// port-lint: tests math/fdim.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fdim

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FdimTest {
    @Test
    fun testFdimf16() {
        assertEquals(F16.fromFloat(3.0f), fdimf16(F16.fromFloat(4.0f), F16.fromFloat(1.0f)))
        assertEquals(F16.fromFloat(0.0f), fdimf16(F16.fromFloat(1.0f), F16.fromFloat(4.0f)))
        assertEquals(F16.fromFloat(0.0f), fdimf16(F16.fromFloat(4.0f), F16.fromFloat(4.0f)))
    }

    @Test
    fun testFdimf() {
        assertEquals(3.0f, fdimf(4.0f, 1.0f))
        assertEquals(0.0f, fdimf(1.0f, 4.0f))
        assertEquals(0.0f, fdimf(4.0f, 4.0f))
        assertTrue(fdimf(Float.NaN, 1.0f).isNaN())
        assertTrue(fdimf(1.0f, Float.NaN).isNaN())
    }

    @Test
    fun testFdim() {
        assertEquals(3.0, fdim(4.0, 1.0))
        assertEquals(0.0, fdim(1.0, 4.0))
        assertEquals(0.0, fdim(4.0, 4.0))
        assertTrue(fdim(Double.NaN, 1.0).isNaN())
        assertTrue(fdim(1.0, Double.NaN).isNaN())
    }

    @Test
    fun testFdimf128() {
        assertEquals(F128.fromDouble(3.0), fdimf128(F128.fromDouble(4.0), F128.fromDouble(1.0)))
        assertEquals(F128.fromDouble(0.0), fdimf128(F128.fromDouble(1.0), F128.fromDouble(4.0)))
        assertEquals(F128.fromDouble(0.0), fdimf128(F128.fromDouble(4.0), F128.fromDouble(4.0)))
    }
}
