// port-lint: tests math/generic/round.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.round

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.doubleToF16
import io.github.kotlinmania.libm.math.support.floattraits.f64ToF128Exact
import io.github.kotlinmania.libm.math.support.hexfloat.hf128
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import kotlin.test.Test
import kotlin.test.assertEquals

class RoundInlineTests {
    @Test
    fun zeroesF16() {
        assertBiteq(round(F16Spec.zero), F16Spec.zero)
        assertBiteq(round(F16Spec.negZero), F16Spec.negZero)
    }

    @Test
    fun sanityCheckF16() {
        assertEquals(doubleToF16(-1.0), round(doubleToF16(-1.0)))
        assertEquals(doubleToF16(3.0), round(doubleToF16(2.8)))
        assertEquals(doubleToF16(-1.0), round(doubleToF16(-0.5)))
        assertEquals(doubleToF16(1.0), round(doubleToF16(0.5)))
        assertEquals(doubleToF16(-2.0), round(doubleToF16(-1.5)))
        assertEquals(doubleToF16(2.0), round(doubleToF16(1.5)))
    }

    @Test
    fun zeroesF32() {
        assertBiteq(round(0.0f), 0.0f)
        assertBiteq(round(-0.0f), -0.0f)
    }

    @Test
    fun sanityCheckF32() {
        assertEquals(-1.0f, round(-1.0f))
        assertEquals(3.0f, round(2.8f))
        assertEquals(-1.0f, round(-0.5f))
        assertEquals(1.0f, round(0.5f))
        assertEquals(-2.0f, round(-1.5f))
        assertEquals(2.0f, round(1.5f))
    }

    @Test
    fun zeroesF64() {
        assertBiteq(round(0.0), 0.0)
        assertBiteq(round(-0.0), -0.0)
    }

    @Test
    fun sanityCheckF64() {
        assertEquals(-1.0, round(-1.0))
        assertEquals(3.0, round(2.8))
        assertEquals(-1.0, round(-0.5))
        assertEquals(1.0, round(0.5))
        assertEquals(-2.0, round(-1.5))
        assertEquals(2.0, round(1.5))
    }

    @Test
    fun zeroesF128() {
        assertBiteq(round(F128Spec.zero), F128Spec.zero)
        assertBiteq(round(F128Spec.negZero), F128Spec.negZero)
    }

    @Test
    fun sanityCheckF128() {
        assertEquals(F128Spec.negOne, round(F128Spec.negOne))
        assertEquals(f64ToF128Exact(3.0), round(hf128("0x1.6666666666666666666666666666p+1")))
        assertEquals(F128Spec.negOne, round(f64ToF128Exact(-0.5)))
        assertEquals(F128Spec.one, round(f64ToF128Exact(0.5)))
        assertEquals(f64ToF128Exact(-2.0), round(f64ToF128Exact(-1.5)))
        assertEquals(f64ToF128Exact(2.0), round(f64ToF128Exact(1.5)))
    }
}
