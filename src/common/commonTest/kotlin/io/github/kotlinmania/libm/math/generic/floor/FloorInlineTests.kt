// port-lint: tests math/generic/floor.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.floor

import io.github.kotlinmania.libm.math.support.env.FpResult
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
    floorStatusFn: (F) -> FpResult<F>,
    cases: List<Triple<F, F, Status>>,
) {
    val roundtrip = listOf(spec.zero, spec.one, spec.negOne, spec.negZero, spec.infinity, spec.negInfinity)
    for (x in roundtrip) {
        val res = floorStatusFn(x)
        assertBiteqSpec(res.value, x, spec, fmtAnyHex(x, spec))
        assertEquals(Status.OK, res.status, fmtAnyHex(x, spec))
    }
    for ((x, expVal, expStat) in cases) {
        val res = floorStatusFn(x)
        assertBiteqSpec(res.value, expVal, spec, fmtAnyHex(x, spec))
        assertEquals(expStat, res.status, fmtAnyHex(x, spec))
    }
}

class FloorInlineTests {
    @Test
    fun specTestsF16() {
        val cases = emptyList<Triple<F16, F16, Status>>()
        specTest(F16Spec, ::floorStatus, cases)
    }

    @Test
    fun sanityCheckF32() {
        assertEquals(0.0f, floor(0.5f))
        assertEquals(1.0f, floor(1.1f))
        assertEquals(2.0f, floor(2.9f))
    }

    @Test
    fun specTestsF32() {
        val cases =
            listOf(
                Triple(0.1f, 0.0f, Status.INEXACT),
                Triple(-0.1f, -1.0f, Status.INEXACT),
                Triple(0.9f, 0.0f, Status.INEXACT),
                Triple(-0.9f, -1.0f, Status.INEXACT),
                Triple(1.1f, 1.0f, Status.INEXACT),
                Triple(-1.1f, -2.0f, Status.INEXACT),
                Triple(1.9f, 1.0f, Status.INEXACT),
                Triple(-1.9f, -2.0f, Status.INEXACT),
            )
        specTest(F32Spec, ::floorStatus, cases)
    }

    @Test
    fun sanityCheckF64() {
        assertEquals(1.0, floor(1.1))
        assertEquals(2.0, floor(2.9))
    }

    @Test
    fun specTestsF64() {
        val cases =
            listOf(
                Triple(0.1, 0.0, Status.INEXACT),
                Triple(-0.1, -1.0, Status.INEXACT),
                Triple(0.9, 0.0, Status.INEXACT),
                Triple(-0.9, -1.0, Status.INEXACT),
                Triple(1.1, 1.0, Status.INEXACT),
                Triple(-1.1, -2.0, Status.INEXACT),
                Triple(1.9, 1.0, Status.INEXACT),
                Triple(-1.9, -2.0, Status.INEXACT),
            )
        specTest(F64Spec, ::floorStatus, cases)
    }

    @Test
    fun specTestsF128() {
        val cases = emptyList<Triple<F128, F128, Status>>()
        specTest(F128Spec, ::floorStatus, cases)
    }
}
