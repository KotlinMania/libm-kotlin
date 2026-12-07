// port-lint: tests math/fminimum_fmaximum.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fminimumfmaximum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test

private fun <F, OS, U, D> fminimumSpecTest(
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
            Triple(spec.nan, spec.zero, spec.nan),
            Triple(spec.zero, spec.nan, spec.nan),
            Triple(spec.nan, spec.nan, spec.nan),
            Triple(spec.zero, spec.negZero, spec.negZero),
            Triple(spec.negZero, spec.zero, spec.negZero),
        )
    for ((x, y, res) in cases) {
        assertBiteqSpec(f(x, y), res, spec, "fminimum(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

private fun <F, OS, U, D> fmaximumSpecTest(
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
            Triple(spec.nan, spec.zero, spec.nan),
            Triple(spec.zero, spec.nan, spec.nan),
            Triple(spec.nan, spec.nan, spec.nan),
            Triple(spec.zero, spec.negZero, spec.zero),
            Triple(spec.negZero, spec.zero, spec.zero),
        )
    for ((x, y, res) in cases) {
        assertBiteqSpec(f(x, y), res, spec, "fmaximum(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

class FminimumFmaximumInlineTests {
    @Test
    fun fminimumSpecTestsF16() {
        fminimumSpecTest(F16Spec, ::fminimumf16)
    }

    @Test
    fun fminimumSpecTestsF32() {
        fminimumSpecTest(F32Spec, ::fminimumf)
    }

    @Test
    fun fminimumSpecTestsF64() {
        fminimumSpecTest(F64Spec, ::fminimum)
    }

    @Test
    fun fminimumSpecTestsF128() {
        fminimumSpecTest(F128Spec, ::fminimumf128)
    }

    @Test
    fun fmaximumSpecTestsF16() {
        fmaximumSpecTest(F16Spec, ::fmaximumf16)
    }

    @Test
    fun fmaximumSpecTestsF32() {
        fmaximumSpecTest(F32Spec, ::fmaximumf)
    }

    @Test
    fun fmaximumSpecTestsF64() {
        fmaximumSpecTest(F64Spec, ::fmaximum)
    }

    @Test
    fun fmaximumSpecTestsF128() {
        fmaximumSpecTest(F128Spec, ::fmaximumf128)
    }
}
