// port-lint: tests math/scalbn.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.scalbn

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test
import kotlin.test.assertTrue

// Tests against N3220
private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F, Int) -> F,
) {
    // `scalbn(±0, n)` returns `±0`.
    assertBiteqSpec(f(spec.negZero, 10), spec.negZero, spec)
    assertBiteqSpec(f(spec.negZero, 0), spec.negZero, spec)
    assertBiteqSpec(f(spec.negZero, -10), spec.negZero, spec)
    assertBiteqSpec(f(spec.zero, 10), spec.zero, spec)
    assertBiteqSpec(f(spec.zero, 0), spec.zero, spec)
    assertBiteqSpec(f(spec.zero, -10), spec.zero, spec)

    // `scalbn(x, 0)` returns `x`.
    assertBiteqSpec(f(spec.min, 0), spec.min, spec)
    assertBiteqSpec(f(spec.max, 0), spec.max, spec)
    assertBiteqSpec(f(spec.infinity, 0), spec.infinity, spec)
    assertBiteqSpec(f(spec.negInfinity, 0), spec.negInfinity, spec)
    assertBiteqSpec(f(spec.zero, 0), spec.zero, spec)
    assertBiteqSpec(f(spec.negZero, 0), spec.negZero, spec)

    // `scalbn(±∞, n)` returns `±∞`.
    assertBiteqSpec(f(spec.infinity, 10), spec.infinity, spec)
    assertBiteqSpec(f(spec.infinity, -10), spec.infinity, spec)
    assertBiteqSpec(f(spec.negInfinity, 10), spec.negInfinity, spec)
    assertBiteqSpec(f(spec.negInfinity, -10), spec.negInfinity, spec)

    // NaN should remain NaNs.
    assertTrue(spec.isNan(f(spec.nan, 10)))
    assertTrue(spec.isNan(f(spec.nan, 0)))
    assertTrue(spec.isNan(f(spec.nan, -10)))
    assertTrue(spec.isNan(f(spec.negNan, 10)))
    assertTrue(spec.isNan(f(spec.negNan, 0)))
    assertTrue(spec.isNan(f(spec.negNan, -10)))
}

class ScalbnInlineTests {
    @Test
    fun specTestF16() {
        specTest(F16Spec, ::scalbnf16)
    }

    @Test
    fun specTestF32() {
        specTest(F32Spec, ::scalbnf)
    }

    @Test
    fun specTestF64() {
        specTest(F64Spec, ::scalbn)
    }

    @Test
    fun specTestF128() {
        specTest(F128Spec, ::scalbnf128)
    }
}
