// port-lint: tests math/fabs.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fabs

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.floattraits.doubleToF16
import io.github.kotlinmania.libm.math.support.floattraits.f32Round
import io.github.kotlinmania.libm.math.support.hexfloat.hf128
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F) -> F,
) {
    assertBiteqSpec(f(spec.zero), spec.zero, spec)
    assertBiteqSpec(f(spec.negZero), spec.zero, spec)
    assertBiteqSpec(f(spec.infinity), spec.infinity, spec)
    assertBiteqSpec(f(spec.negInfinity), spec.infinity, spec)
    assertTrue(spec.isNan(f(spec.nan)))
    assertTrue(spec.isSignPositive(f(spec.nan)))
    assertTrue(spec.isSignPositive(f(spec.negNan)))
}

class FabsInlineTests {
    @Test
    fun sanityCheckF16() {
        assertEquals(F16Spec.one, fabsf16(F16Spec.negOne))
        assertEquals(doubleToF16(2.8), fabsf16(doubleToF16(2.8)))
    }

    @Test
    fun specTestsF16() {
        specTest(F16Spec, ::fabsf16)
    }

    @Test
    fun sanityCheckF32() {
        assertEquals(1.0f, fabsf(-1.0f))
        assertEquals(f32Round(2.8f), fabsf(2.8f))
    }

    @Test
    fun specTestsF32() {
        specTest(F32Spec, ::fabsf)
    }

    @Test
    fun sanityCheckF64() {
        assertEquals(1.0, fabs(-1.0))
        assertEquals(2.8, fabs(2.8))
    }

    @Test
    fun specTestsF64() {
        specTest(F64Spec, ::fabs)
    }

    @Test
    fun sanityCheckF128() {
        assertEquals(F128Spec.one, fabsf128(F128Spec.negOne))
        val v = hf128("0x1.6666666666666666666666666666p+1")
        assertEquals(v, fabsf128(v))
    }

    @Test
    fun specTestsF128() {
        specTest(F128Spec, ::fabsf128)
    }
}
