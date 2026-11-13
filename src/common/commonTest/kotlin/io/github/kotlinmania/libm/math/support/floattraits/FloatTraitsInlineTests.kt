// port-lint: tests math/support/float_traits.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.floattraits

import io.github.kotlinmania.libm.math.support.hexfloat.hf128
import io.github.kotlinmania.libm.math.support.hexfloat.hf16
import io.github.kotlinmania.libm.math.support.hexfloat.hf32
import io.github.kotlinmania.libm.math.support.hexfloat.hf64
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import io.github.kotlinmania.rustlang.core.U128
import kotlin.test.Test
import kotlin.test.assertEquals

class FloatTraitsInlineTests {
    @Test
    fun checkF16() {
        assertEquals(0x1Fu, F16Spec.expSat)
        assertEquals(15u, F16Spec.expBias)
        assertEquals(15, F16Spec.expMax)
        assertEquals(-14, F16Spec.expMin)
        assertEquals(-24, F16Spec.expMinSubnorm)

        assertEquals(0, F16Spec.expUnbiased(F16Spec.fracPi2))
        assertEquals(-1, F16Spec.expUnbiased(hf16("0x1p-1")))
        assertEquals(15, F16Spec.expUnbiased(F16Spec.max))
        assertEquals(15, F16Spec.expUnbiased(F16Spec.min))
        assertEquals(-14, F16Spec.expUnbiased(F16Spec.minPositiveNormal))
        assertEquals(-15, F16Spec.expUnbiased(F16Spec.zero))
        assertEquals(-15, F16Spec.expUnbiased(F16Spec.fromBits(0x1u)))

        assertBiteq(F16Spec.fromParts(true, F16Spec.expBias, 0u), F16Spec.negOne)
        assertBiteq(F16Spec.fromParts(false, 10u + F16Spec.expBias, 0u), hf16("0x1p10"))
        assertBiteq(F16Spec.fromParts(false, 0u, 1u), F16Spec.fromBits(0x1u))
    }

    @Test
    fun checkF32() {
        assertEquals(0xFFu, F32Spec.expSat)
        assertEquals(127u, F32Spec.expBias)
        assertEquals(127, F32Spec.expMax)
        assertEquals(-126, F32Spec.expMin)
        assertEquals(-149, F32Spec.expMinSubnorm)

        assertEquals(0, F32Spec.expUnbiased(F32Spec.fracPi2))
        assertEquals(-1, F32Spec.expUnbiased(1.0f / 2.0f))
        assertEquals(127, F32Spec.expUnbiased(F32Spec.max))
        assertEquals(127, F32Spec.expUnbiased(F32Spec.min))
        assertEquals(-126, F32Spec.expUnbiased(F32Spec.minPositiveNormal))
        assertEquals(-127, F32Spec.expUnbiased(F32Spec.zero))
        assertEquals(-127, F32Spec.expUnbiased(F32Spec.fromBits(0x1u)))

        assertBiteq(F32Spec.fromParts(true, F32Spec.expBias, 0u), -1.0f)
        assertBiteq(F32Spec.fromParts(false, 10u + F32Spec.expBias, 0u), hf32("0x1p10"))
        assertBiteq(F32Spec.fromParts(false, 0u, 1u), F32Spec.fromBits(0x1u))
    }

    @Test
    fun checkF64() {
        assertEquals(0x7FFu, F64Spec.expSat)
        assertEquals(1023u, F64Spec.expBias)
        assertEquals(1023, F64Spec.expMax)
        assertEquals(-1022, F64Spec.expMin)
        assertEquals(-1074, F64Spec.expMinSubnorm)

        assertEquals(0, F64Spec.expUnbiased(F64Spec.fracPi2))
        assertEquals(-1, F64Spec.expUnbiased(1.0 / 2.0))
        assertEquals(1023, F64Spec.expUnbiased(F64Spec.max))
        assertEquals(1023, F64Spec.expUnbiased(F64Spec.min))
        assertEquals(-1022, F64Spec.expUnbiased(F64Spec.minPositiveNormal))
        assertEquals(-1023, F64Spec.expUnbiased(F64Spec.zero))
        assertEquals(-1023, F64Spec.expUnbiased(F64Spec.fromBits(0x1uL)))

        assertBiteq(F64Spec.fromParts(true, F64Spec.expBias, 0uL), -1.0)
        assertBiteq(F64Spec.fromParts(false, 10u + F64Spec.expBias, 0uL), hf64("0x1p10"))
        assertBiteq(F64Spec.fromParts(false, 0u, 1uL), F64Spec.fromBits(0x1uL))
    }

    @Test
    fun checkF128() {
        assertEquals(0x7FFFu, F128Spec.expSat)
        assertEquals(16383u, F128Spec.expBias)
        assertEquals(16383, F128Spec.expMax)
        assertEquals(-16382, F128Spec.expMin)
        assertEquals(-16494, F128Spec.expMinSubnorm)

        assertEquals(0, F128Spec.expUnbiased(F128Spec.fracPi2))
        assertEquals(-1, F128Spec.expUnbiased(hf128("0x1p-1")))
        assertEquals(16383, F128Spec.expUnbiased(F128Spec.max))
        assertEquals(16383, F128Spec.expUnbiased(F128Spec.min))
        assertEquals(-16382, F128Spec.expUnbiased(F128Spec.minPositiveNormal))
        assertEquals(-16383, F128Spec.expUnbiased(F128Spec.zero))
        assertEquals(-16383, F128Spec.expUnbiased(F128Spec.fromBits(U128.ONE)))

        assertBiteq(F128Spec.fromParts(true, F128Spec.expBias, U128.ZERO), F128Spec.negOne)
        assertBiteq(F128Spec.fromParts(false, 10u + F128Spec.expBias, U128.ZERO), hf128("0x1p10"))
        assertBiteq(F128Spec.fromParts(false, 0u, U128.ONE), F128Spec.fromBits(U128.ONE))
    }
}
