// port-lint: tests math/generic/trunc.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.trunc

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.hexfloat.hf32
import io.github.kotlinmania.libm.math.support.hexfloat.hf64
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import kotlin.test.Test
import kotlin.test.assertEquals

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    truncStatusFn: (F) -> FpResult<F>,
    cases: List<Triple<F, F, Status>>,
) {
    val roundtrip = listOf(spec.zero, spec.one, spec.negOne, spec.negZero, spec.infinity, spec.negInfinity)
    for (x in roundtrip) {
        val res = truncStatusFn(x)
        assertBiteqSpec(res.value, x, spec, fmtAnyHex(x, spec))
        assertEquals(Status.OK, res.status, fmtAnyHex(x, spec))
    }
    for ((x, expVal, expStat) in cases) {
        val res = truncStatusFn(x)
        assertBiteqSpec(res.value, expVal, spec, fmtAnyHex(x, spec))
        assertEquals(expStat, res.status, fmtAnyHex(x, spec))
    }
}

class TruncInlineTests {
    @Test
    fun specTestsF16() {
        val cases = emptyList<Triple<F16, F16, Status>>()
        specTest(F16Spec, ::truncStatus, cases)
    }

    @Test
    fun sanityCheckF32() {
        assertEquals(0.0f, trunc(0.5f))
        assertEquals(1.0f, trunc(1.1f))
        assertEquals(2.0f, trunc(2.9f))
    }

    @Test
    fun specTestsF32() {
        val cases =
            listOf(
                Triple(0.1f, 0.0f, Status.INEXACT),
                Triple(-0.1f, -0.0f, Status.INEXACT),
                Triple(0.9f, 0.0f, Status.INEXACT),
                Triple(-0.9f, -0.0f, Status.INEXACT),
                Triple(1.1f, 1.0f, Status.INEXACT),
                Triple(-1.1f, -1.0f, Status.INEXACT),
                Triple(1.9f, 1.0f, Status.INEXACT),
                Triple(-1.9f, -1.0f, Status.INEXACT),
            )
        specTest(F32Spec, ::truncStatus, cases)

        assertBiteq(trunc(1.1f), 1.0f)
        assertBiteq(trunc(1.1), 1.0)

        // C1
        assertBiteq(trunc(hf32("0x1p23")), hf32("0x1p23"))
        assertBiteq(trunc(hf64("0x1p52")), hf64("0x1p52"))
        assertBiteq(trunc(hf32("-0x1p23")), hf32("-0x1p23"))
        assertBiteq(trunc(hf64("-0x1p52")), hf64("-0x1p52"))

        // C2
        assertBiteq(trunc(hf32("0x1p-1")), 0.0f)
        assertBiteq(trunc(hf64("0x1p-1")), 0.0)
        assertBiteq(trunc(hf32("-0x1p-1")), -0.0f)
        assertBiteq(trunc(hf64("-0x1p-1")), -0.0)
    }

    @Test
    fun sanityCheckF64() {
        assertEquals(1.0, trunc(1.1))
        assertEquals(2.0, trunc(2.9))
    }

    @Test
    fun specTestsF64() {
        val cases =
            listOf(
                Triple(0.1, 0.0, Status.INEXACT),
                Triple(-0.1, -0.0, Status.INEXACT),
                Triple(0.9, 0.0, Status.INEXACT),
                Triple(-0.9, -0.0, Status.INEXACT),
                Triple(1.1, 1.0, Status.INEXACT),
                Triple(-1.1, -1.0, Status.INEXACT),
                Triple(1.9, 1.0, Status.INEXACT),
                Triple(-1.9, -1.0, Status.INEXACT),
            )
        specTest(F64Spec, ::truncStatus, cases)
    }

    @Test
    fun specTestsF128() {
        val cases = emptyList<Triple<F128, F128, Status>>()
        specTest(F128Spec, ::truncStatus, cases)
    }
}
