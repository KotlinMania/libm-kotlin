// port-lint: tests math/copysign.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.copysign

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F, F) -> F,
) {
    assertBiteqSpec(f(spec.zero, spec.zero), spec.zero, spec)
    assertBiteqSpec(f(spec.negZero, spec.zero), spec.zero, spec)
    assertBiteqSpec(f(spec.zero, spec.negZero), spec.negZero, spec)
    assertBiteqSpec(f(spec.negZero, spec.negZero), spec.negZero, spec)
    assertBiteqSpec(f(spec.one, spec.one), spec.one, spec)
    assertBiteqSpec(f(spec.negOne, spec.one), spec.one, spec)
    assertBiteqSpec(f(spec.one, spec.negOne), spec.negOne, spec)
    assertBiteqSpec(f(spec.negOne, spec.negOne), spec.negOne, spec)
    assertBiteqSpec(f(spec.infinity, spec.infinity), spec.infinity, spec)
    assertBiteqSpec(f(spec.negInfinity, spec.infinity), spec.infinity, spec)
    assertBiteqSpec(f(spec.infinity, spec.negInfinity), spec.negInfinity, spec)
    assertBiteqSpec(f(spec.negInfinity, spec.negInfinity), spec.negInfinity, spec)
    // Not required but we expect it
    assertBiteqSpec(f(spec.nan, spec.nan), spec.nan, spec)
    assertBiteqSpec(f(spec.negNan, spec.nan), spec.nan, spec)
    assertBiteqSpec(f(spec.nan, spec.negNan), spec.negNan, spec)
    assertBiteqSpec(f(spec.negNan, spec.negNan), spec.negNan, spec)
}

class CopysignInlineTests {
    @Test
    fun specTestsF16() {
        specTest(F16Spec, ::copysignf16)
    }

    @Test
    fun specTestsF32() {
        specTest(F32Spec, ::copysignf)
    }

    @Test
    fun specTestsF64() {
        specTest(F64Spec, ::copysign)
    }

    @Test
    fun specTestsF128() {
        specTest(F128Spec, ::copysignf128)
    }
}
