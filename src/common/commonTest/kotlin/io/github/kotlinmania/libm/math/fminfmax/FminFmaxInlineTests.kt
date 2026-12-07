// port-lint: tests math/fmin_fmax.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fminfmax

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test

private fun <F, OS, U, D> fminSpecTest(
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
        )
    for ((x, y, res) in cases) {
        assertBiteqSpec(f(x, y), res, spec, "fmin(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

private fun <F, OS, U, D> fmaxSpecTest(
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
        )
    for ((x, y, res) in cases) {
        assertBiteqSpec(f(x, y), res, spec, "fmax(${fmtAnyHex(x, spec)}, ${fmtAnyHex(y, spec)})")
    }
}

class FminFmaxInlineTests {
    @Test
    fun fminSpecTestsF16() {
        fminSpecTest(F16Spec, ::fminf16)
    }

    @Test
    fun fminSpecTestsF32() {
        fminSpecTest(F32Spec, ::fminf)
    }

    @Test
    fun fminSpecTestsF64() {
        fminSpecTest(F64Spec, ::fmin)
    }

    @Test
    fun fminSpecTestsF128() {
        fminSpecTest(F128Spec, ::fminf128)
    }

    @Test
    fun fmaxSpecTestsF16() {
        fmaxSpecTest(F16Spec, ::fmaxf16)
    }

    @Test
    fun fmaxSpecTestsF32() {
        fmaxSpecTest(F32Spec, ::fmaxf)
    }

    @Test
    fun fmaxSpecTestsF64() {
        fmaxSpecTest(F64Spec, ::fmax)
    }

    @Test
    fun fmaxSpecTestsF128() {
        fmaxSpecTest(F128Spec, ::fmaxf128)
    }
}
