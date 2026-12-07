// port-lint: tests math/generic/rint.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.rint

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import kotlin.test.Test
import kotlin.test.assertEquals

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    rintRoundFn: (F, Round) -> FpResult<F>,
    cases: List<Triple<F, F, Status>>,
) {
    val roundtrip = listOf(spec.zero, spec.one, spec.negOne, spec.negZero, spec.infinity, spec.negInfinity)
    for (x in roundtrip) {
        val res = rintRoundFn(x, Round.Nearest)
        assertBiteqSpec(res.value, x, spec, "rint_round(${fmtAnyHex(x, spec)})")
        assertEquals(Status.OK, res.status)
    }
    for ((x, expVal, expStat) in cases) {
        val res = rintRoundFn(x, Round.Nearest)
        assertBiteqSpec(res.value, expVal, spec, "rint_round(${fmtAnyHex(x, spec)})")
        assertEquals(expStat, res.status)
    }
}

class RintInlineTests {
    @Test
    fun specTestsF16() {
        val cases = emptyList<Triple<F16, F16, Status>>()
        specTest(F16Spec, ::rintRound, cases)
    }

    @Test
    fun specTestsF32() {
        val cases =
            listOf(
                Triple(0.1f, 0.0f, Status.OK),
                Triple(-0.1f, -0.0f, Status.OK),
                Triple(0.5f, 0.0f, Status.OK),
                Triple(-0.5f, -0.0f, Status.OK),
                Triple(0.9f, 1.0f, Status.OK),
                Triple(-0.9f, -1.0f, Status.OK),
                Triple(1.1f, 1.0f, Status.OK),
                Triple(-1.1f, -1.0f, Status.OK),
                Triple(1.5f, 2.0f, Status.OK),
                Triple(-1.5f, -2.0f, Status.OK),
                Triple(1.9f, 2.0f, Status.OK),
                Triple(-1.9f, -2.0f, Status.OK),
                Triple(2.8f, 3.0f, Status.OK),
                Triple(-2.8f, -3.0f, Status.OK),
            )
        specTest(F32Spec, ::rintRound, cases)
    }

    @Test
    fun specTestsF64() {
        val cases =
            listOf(
                Triple(0.1, 0.0, Status.OK),
                Triple(-0.1, -0.0, Status.OK),
                Triple(0.5, 0.0, Status.OK),
                Triple(-0.5, -0.0, Status.OK),
                Triple(0.9, 1.0, Status.OK),
                Triple(-0.9, -1.0, Status.OK),
                Triple(1.1, 1.0, Status.OK),
                Triple(-1.1, -1.0, Status.OK),
                Triple(1.5, 2.0, Status.OK),
                Triple(-1.5, -2.0, Status.OK),
                Triple(1.9, 2.0, Status.OK),
                Triple(-1.9, -2.0, Status.OK),
                Triple(2.8, 3.0, Status.OK),
                Triple(-2.8, -3.0, Status.OK),
            )
        specTest(F64Spec, ::rintRound, cases)
    }

    @Test
    fun specTestsF128() {
        val cases = emptyList<Triple<F128, F128, Status>>()
        specTest(F128Spec, ::rintRound, cases)
    }
}
