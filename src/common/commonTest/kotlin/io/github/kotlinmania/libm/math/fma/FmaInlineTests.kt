// port-lint: tests math/fma.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.fma

import io.github.kotlinmania.libm.math.generic.fma.fmaRound
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.floattraits.f32FromBits
import io.github.kotlinmania.libm.math.support.hexfloat.hf64
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import io.github.kotlinmania.libm.math.support.macros.assertBiteqSpec
import kotlin.test.Test
import kotlin.test.assertEquals

private fun <F, OS, U, D> specTest(
    spec: FloatSpec<F, OS, U, D>,
    f: (F, F, F) -> F,
) {
    val x = spec.fromBits(spec.intSpec.one)
    val y = spec.fromBits(spec.intSpec.one)
    val z = spec.zero
    assertBiteqSpec(f(x, y, z), spec.zero, spec)
    assertBiteqSpec(f(x, spec.neg(y), z), spec.negZero, spec)
    assertBiteqSpec(f(spec.neg(x), y, z), spec.negZero, spec)
    assertBiteqSpec(f(spec.neg(x), spec.neg(y), z), spec.zero, spec)
}

class FmaInlineTests {
    @Test
    fun specTestF32() {
        specTest(F32Spec, ::fmaf)
        specTest(F32Spec) { x, y, z -> fmaRound(x, y, z, Round.Nearest).value }
    }

    @Test
    fun specTestF64() {
        specTest(F64Spec, ::fma)
        val expectUnderflow =
            listOf(
                listOf(
                    hf64("0x1.0p-1070"),
                    hf64("0x1.0p-1070"),
                    hf64("0x1.ffffffffffffp-1023"),
                    hf64("0x0.ffffffffffff8p-1022"),
                ),
                listOf(
                    hf64("0x1.0p-1070"),
                    hf64("0x1.0p-1070"),
                    hf64("-0x1.0p-1022"),
                    hf64("-0x1.0p-1022"),
                ),
            )
        for (entry in expectUnderflow) {
            val x = entry[0]
            val y = entry[1]
            val z = entry[2]
            val res = entry[3]
            val out = fmaRound(x, y, z, Round.Nearest)
            assertBiteq(out.value, res)
            assertEquals(Status.UNDERFLOW, out.status)
        }
    }

    @Test
    fun specTestF128() {
        specTest(F128Spec, ::fmaf128)
    }

    @Test
    fun issue263() {
        val a = f32FromBits(1266679807u)
        val b = f32FromBits(1300234242u)
        val c = f32FromBits(1115553792u)
        val expected = f32FromBits(1501560833u)
        assertEquals(expected, fmaf(a, b, c))
    }

    @Test
    fun fmaSegfault() {
        assertEquals(
            -0.00000000000000022204460492503126,
            fma(-0.0000000000000002220446049250313, -0.0000000000000002220446049250313, -0.0000000000000002220446049250313),
        )
        assertEquals(-0.007936000000000007, fma(-0.992, -0.992, -0.992))
    }

    @Test
    fun fmaSbb() {
        assertEquals(
            -3991680619069439e277,
            fma(-(1.0 - F64Spec.epsilon), F64Spec.min, F64Spec.min),
        )
    }

    @Test
    fun fmaUnderflow() {
        assertEquals(0.0, fma(1.1102230246251565e-16, -9.812526705433188e-305, 1.0894e-320))
    }
}
