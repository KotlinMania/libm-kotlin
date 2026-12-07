// port-lint: tests math/generic/sqrt.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.sqrt

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.floattraits.doubleToF16
import io.github.kotlinmania.libm.math.support.floattraits.f128FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f128ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f32FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f32ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f64FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f64ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f64ToF128Exact
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.rustlang.core.U128
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    sqrtRoundFn: (F, Round) -> FpResult<F>,
) {
    val nanInputs = listOf(spec.negInfinity, spec.negOne, spec.nan, spec.min)
    val roundtrip = listOf(spec.zero, spec.negZero, spec.infinity)
    for (x in nanInputs) {
        val res = sqrtRoundFn(x, Round.Nearest)
        assertTrue(spec.isNan(res.value))
        assertEquals(Status.INVALID, res.status)
    }
    for (x in roundtrip) {
        val res = sqrtRoundFn(x, Round.Nearest)
        assertBiteqSpec(res.value, x, spec)
        assertEquals(Status.OK, res.status)
    }
}

class SqrtInlineTests {
    @Test
    fun sanityCheckF16() {
        assertBiteq(sqrt(doubleToF16(100.0)), doubleToF16(10.0))
        assertBiteq(sqrt(doubleToF16(4.0)), doubleToF16(2.0))
    }

    @Test
    fun specTestsF16() {
        specTest(F16Spec, ::sqrtRound)
    }

    @Test
    fun conformanceTestsF16() {
        val cases =
            listOf(
                Pair(F16Spec.pi, 0x3f17u.toUShort()),
                Pair(F16.fromBits(0x70e2u), 0x5640u.toUShort()),
                Pair(F16.fromBits(0x000fu), 0x13bfu.toUShort()),
                Pair(F16Spec.infinity, F16Spec.infinity.toBits()),
            )
        for ((input, output) in cases) {
            assertBiteq(sqrt(input), F16.fromBits(output))
        }
    }

    @Test
    fun sanityCheckF32() {
        assertBiteq(sqrt(100.0f), 10.0f)
        assertBiteq(sqrt(4.0f), 2.0f)
    }

    @Test
    fun specTestsF32() {
        specTest(F32Spec, ::sqrtRound)
    }

    @Test
    fun conformanceTestsF32() {
        val cases =
            listOf(
                Pair(F32Spec.pi, 0x3fe2dfc5u),
                Pair(10000.0f, 0x42c80000u),
                Pair(f32FromBits(0x0000000fu), 0x1b2f456fu),
                Pair(F32Spec.infinity, f32ToBits(F32Spec.infinity)),
            )
        for ((input, output) in cases) {
            assertBiteq(sqrt(input), f32FromBits(output))
        }
    }

    @Test
    fun sanityCheckF64() {
        assertBiteq(sqrt(100.0), 10.0)
        assertBiteq(sqrt(4.0), 2.0)
    }

    @Test
    fun specTestsF64() {
        specTest(F64Spec, ::sqrtRound)
    }

    @Test
    fun conformanceTestsF64() {
        val cases =
            listOf(
                Pair(F64Spec.pi, 0x3ffc5bf891b4ef6auL),
                Pair(10000.0, 0x4059000000000000uL),
                Pair(f64FromBits(0x0000000fuL), 0x1e7efbdeb14f4edauL),
                Pair(F64Spec.infinity, f64ToBits(F64Spec.infinity)),
            )
        for ((input, output) in cases) {
            assertBiteq(sqrt(input), f64FromBits(output))
        }
    }

    @Test
    fun sanityCheckF128() {
        assertBiteq(sqrt(f64ToF128Exact(100.0)), f64ToF128Exact(10.0))
        assertBiteq(sqrt(f64ToF128Exact(4.0)), f64ToF128Exact(2.0))
    }

    @Test
    fun specTestsF128() {
        specTest(F128Spec, ::sqrtRound)
    }

    @Test
    fun conformanceTestsF128() {
        val cases =
            listOf(
                Pair(F128Spec.pi, U128(0x3fffc5bf891b4ef6uL, 0xaa79c3b0520d5db9uL)),
                Pair(f128FromBits(U128(0x400c388000000000uL, 0x0uL)), U128(0x4005900000000000uL, 0x0uL)),
                Pair(f128FromBits(U128.fromUInt(0x0000000fu)), U128(0x1fc9efbdeb14f4eduL, 0x9b17ae807907e1e9uL)),
                Pair(F128Spec.infinity, f128ToBits(F128Spec.infinity)),
            )
        for ((input, output) in cases) {
            assertBiteq(sqrt(input), f128FromBits(output))
        }
    }
}
