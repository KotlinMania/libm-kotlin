// port-lint: tests math/fminimum_fmaximum_num.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fminimumfmaximumnum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test

private fun <F, OS, U, D> fminimumNumSpecTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F, F) -> F,
) {
    val cases =
        listOf(
            Triple(spec.zero, spec.zero, spec.zero),
            Triple(spec.one, spec.one, spec.one),
            Triple(spec.zero, spec.one, spec.zero),
            Triple(spec.one, spec.zero, spec.zero),
            Triple(spec.zero, spec.negOne, spec.negOne),
            Triple(spec.negOne, spec.zero, spec.negOne),
            Triple(spec.infinity, spec.zero, spec.zero),
            Triple(spec.negInfinity, spec.zero, spec.negInfinity),
            Triple(spec.nan, spec.zero, spec.zero),
            Triple(spec.zero, spec.nan, spec.zero),
            Triple(spec.nan, spec.nan, spec.nan),
            Triple(spec.zero, spec.negZero, spec.negZero),
            Triple(spec.negZero, spec.zero, spec.negZero),
        )
    for ((x, y, res) in cases) {
        val actual = f(x, y)
        assertBiteqSpec(actual, res, spec, "fminimum_num(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

private fun <F, OS, U, D> fmaximumNumSpecTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F, F) -> F,
) {
    val cases =
        listOf(
            Triple(spec.zero, spec.zero, spec.zero),
            Triple(spec.one, spec.one, spec.one),
            Triple(spec.zero, spec.one, spec.one),
            Triple(spec.one, spec.zero, spec.one),
            Triple(spec.zero, spec.negOne, spec.zero),
            Triple(spec.negOne, spec.zero, spec.zero),
            Triple(spec.infinity, spec.zero, spec.infinity),
            Triple(spec.negInfinity, spec.zero, spec.zero),
            Triple(spec.nan, spec.zero, spec.zero),
            Triple(spec.zero, spec.nan, spec.zero),
            Triple(spec.nan, spec.nan, spec.nan),
            Triple(spec.zero, spec.negZero, spec.zero),
            Triple(spec.negZero, spec.zero, spec.zero),
        )
    for ((x, y, res) in cases) {
        val actual = f(x, y)
        assertBiteqSpec(actual, res, spec, "fmaximum_num(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

class FminimumFmaximumNumInlineTests {
    @Test
    fun fminimumNumSpecTestsF16() {
        fminimumNumSpecTest(F16Spec, ::fminimumNumf16)
    }

    @Test
    fun fminimumNumSpecTestsF32() {
        fminimumNumSpecTest(F32Spec, ::fminimumNumf)
    }

    @Test
    fun fminimumNumSpecTestsF64() {
        fminimumNumSpecTest(F64Spec, ::fminimumNum)
    }

    @Test
    fun fminimumNumSpecTestsF128() {
        fminimumNumSpecTest(F128Spec, ::fminimumNumf128)
    }

    @Test
    fun fmaximumNumSpecTestsF16() {
        fmaximumNumSpecTest(F16Spec, ::fmaximumNumf16)
    }

    @Test
    fun fmaximumNumSpecTestsF32() {
        fmaximumNumSpecTest(F32Spec, ::fmaximumNumf)
    }

    @Test
    fun fmaximumNumSpecTestsF64() {
        fmaximumNumSpecTest(F64Spec, ::fmaximumNum)
    }

    @Test
    fun fmaximumNumSpecTestsF128() {
        fmaximumNumSpecTest(F128Spec, ::fmaximumNumf128)
    }
}
