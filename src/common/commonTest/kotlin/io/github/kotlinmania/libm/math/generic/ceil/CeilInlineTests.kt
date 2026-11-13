// port-lint: tests math/generic/ceil.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.ceil

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.floattraits.doubleToF16
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.libm.math.support.hexfloat.hf128
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test
import kotlin.test.assertEquals

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    ceilStatusFn: (F) -> FpResult<F>,
    cases: List<Triple<F, F, Status>>,
) {
    val roundtrip = listOf(spec.zero, spec.one, spec.negOne, spec.negZero, spec.infinity, spec.negInfinity)
    for (x in roundtrip) {
        val res = ceilStatusFn(x)
        assertBiteqSpec(res.value, x, spec, fmtAnyHex(x, spec))
        assertEquals(Status.OK, res.status, fmtAnyHex(x, spec))
    }
    for ((x, expVal, expStat) in cases) {
        val res = ceilStatusFn(x)
        assertBiteqSpec(res.value, expVal, spec, fmtAnyHex(x, spec))
        assertEquals(expStat, res.status, fmtAnyHex(x, spec))
    }
}

class CeilInlineTests {
    @Test
    fun specTestsF16() {
        val cases =
            listOf(
                Triple(doubleToF16(0.1), doubleToF16(1.0), Status.INEXACT),
                Triple(doubleToF16(-0.1), doubleToF16(-0.0), Status.INEXACT),
                Triple(doubleToF16(0.9), doubleToF16(1.0), Status.INEXACT),
                Triple(doubleToF16(-0.9), doubleToF16(-0.0), Status.INEXACT),
                Triple(doubleToF16(1.1), doubleToF16(2.0), Status.INEXACT),
                Triple(doubleToF16(-1.1), doubleToF16(-1.0), Status.INEXACT),
                Triple(doubleToF16(1.9), doubleToF16(2.0), Status.INEXACT),
                Triple(doubleToF16(-1.9), doubleToF16(-1.0), Status.INEXACT),
            )
        specTest(F16Spec, ::ceilStatus, cases)
    }

    @Test
    fun sanityCheckF32() {
        assertEquals(2.0f, ceil(1.1f))
        assertEquals(3.0f, ceil(2.9f))
    }

    @Test
    fun specTestsF32() {
        val cases =
            listOf(
                Triple(0.1f, 1.0f, Status.INEXACT),
                Triple(-0.1f, -0.0f, Status.INEXACT),
                Triple(0.9f, 1.0f, Status.INEXACT),
                Triple(-0.9f, -0.0f, Status.INEXACT),
                Triple(1.1f, 2.0f, Status.INEXACT),
                Triple(-1.1f, -1.0f, Status.INEXACT),
                Triple(1.9f, 2.0f, Status.INEXACT),
                Triple(-1.9f, -1.0f, Status.INEXACT),
            )
        specTest(F32Spec, ::ceilStatus, cases)
    }

    @Test
    fun sanityCheckF64() {
        assertEquals(2.0, ceil(1.1))
        assertEquals(3.0, ceil(2.9))
    }

    @Test
    fun specTestsF64() {
        val cases =
            listOf(
                Triple(0.1, 1.0, Status.INEXACT),
                Triple(-0.1, -0.0, Status.INEXACT),
                Triple(0.9, 1.0, Status.INEXACT),
                Triple(-0.9, -0.0, Status.INEXACT),
                Triple(1.1, 2.0, Status.INEXACT),
                Triple(-1.1, -1.0, Status.INEXACT),
                Triple(1.9, 2.0, Status.INEXACT),
                Triple(-1.9, -1.0, Status.INEXACT),
            )
        specTest(F64Spec, ::ceilStatus, cases)
    }

    @Test
    fun specTestsF128() {
        val f0p1 = hf128("0x1.999999999999999999999999999ap-4")
        val f0p9 = hf128("0x1.cccccccccccccccccccccccccccdp-1")
        val f1p1 = hf128("0x1.199999999999999999999999999ap+0")
        val f1p9 = hf128("0x1.e666666666666666666666666666p+0")
        val f2p0 = hf128("0x1p+1")
        val cases =
            listOf(
                Triple(f0p1, F128Spec.one, Status.INEXACT),
                Triple(F128Spec.neg(f0p1), F128Spec.negZero, Status.INEXACT),
                Triple(f0p9, F128Spec.one, Status.INEXACT),
                Triple(F128Spec.neg(f0p9), F128Spec.negZero, Status.INEXACT),
                Triple(f1p1, f2p0, Status.INEXACT),
                Triple(F128Spec.neg(f1p1), F128Spec.negOne, Status.INEXACT),
                Triple(f1p9, f2p0, Status.INEXACT),
                Triple(F128Spec.neg(f1p9), F128Spec.negOne, Status.INEXACT),
            )
        specTest(F128Spec, ::ceilStatus, cases)
    }
}
