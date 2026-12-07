// port-lint: tests math/support/hex_float.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.hexfloat

import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.doubleToF16
import io.github.kotlinmania.libm.math.support.floattraits.f128ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f32FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f32ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f64ToBits
import io.github.kotlinmania.libm.math.support.floattraits.f64ToF128Exact
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import io.github.kotlinmania.libm.math.support.macros.f16NextUp
import io.github.kotlinmania.libm.math.support.macros.powiF32
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.rustlang.core.U128
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun roundingProperties(s: String): HexFloatParseError? {
    val rD = parseAny(s, 16u, 10u, Round.Negative)
    if (rD.error != null) return rD.error
    val rU = parseAny(s, 16u, 10u, Round.Positive)
    if (rU.error != null) return rU.error
    val rZ = parseAny(s, 16u, 10u, Round.Zero)
    if (rZ.error != null) return rZ.error
    val rN = parseAny(s, 16u, 10u, Round.Nearest)
    if (rN.error != null) return rN.error

    val xd = rD.bits
    val s0 = rD.status
    val xu = rU.bits
    val s1 = rU.status
    val xz = rZ.bits
    val s2 = rZ.status
    val xn = rN.bits
    val s3 = rN.status

    if (s0 == Status.OK) {
        assertEquals(s0, s1)
        assertEquals(s0, s2)
        assertEquals(s0, s3)
        assertEquals(xd, xu)
        assertEquals(xd, xz)
        assertEquals(xd, xn)
    } else {
        assertTrue(listOf(s0, s1, s2, s3).all { it.inexact() })
        val xd1 = F16.fromBits(xd.toUShort())
        val xu1 = F16.fromBits(xu.toUShort())
        val xz1 = F16.fromBits(xz.toUShort())
        val xn1 = F16.fromBits(xn.toUShort())
        assertBiteq(f16NextUp(xd1), xu1, "s=$s")
        val signs = listOf(xd1, xu1, xz1, xn1).map { F16Spec.isSignNegative(it) }
        if (signs == listOf(true, true, true, true)) {
            assertBiteq(xz1, xu1)
        } else {
            assertEquals(listOf(false, false, false, false), signs)
            assertBiteq(xz1, xd1)
        }
        if (xn1.toBits() != xd1.toBits()) {
            assertBiteq(xn1, xu1)
        }
    }
    return null
}

class HexFloatInlineTests {
    @Test
    fun testRounding() {
        val n = 1 shl 14
        for (i in -n until n) {
            val u = i.rotateRight(11).toUInt()
            val s = hexf32(f32FromBits(u))
            assertNull(roundingProperties(s))
        }
    }

    @Test
    fun testParseAny() {
        for (k in -149..127) {
            val s = "0x1p$k"
            val x = hf32(s)
            val y = if (k < 0) powiF32(0.5f, -k) else powiF32(2.0f, k)
            assertEquals(y, x)
        }
        val s1 = "0x.0000000p-121".encodeToByteArray()
        for (e in 0 until 40) {
            val twoPowE = powiF32(2.0f, e)
            for (k1 in 0 until (1 shl 15)) {
                val expected = f32FromBits(k1.toUInt()) * twoPowE
                val x1 = hf32(s1.decodeToString())
                assertEquals(f32ToBits(expected), f32ToBits(x1))
                for (i in 9 downTo 3) {
                    val b = s1[i].toInt() and 0xFF
                    if (b == 'f'.code) {
                        s1[i] = '0'.code.toByte()
                    } else if (b == '9'.code) {
                        s1[i] = 'a'.code.toByte()
                        break
                    } else {
                        s1[i] = (b + 1).toByte()
                        break
                    }
                }
            }
            for (i1 in 14 downTo 12) {
                val b = s1[i1].toInt() and 0xFF
                if (b == '0'.code) {
                    s1[i1] = '9'.code.toByte()
                } else {
                    s1[i1] = (b - 1).toByte()
                    break
                }
            }
            for (i2 in 9 downTo 3) {
                s1[i2] = '0'.code.toByte()
            }
        }
    }

    @Test
    fun roundingExtremeUnderflow() {
        for (k in 1 until 1000) {
            val s = "0x1p${-149 - k}"
            val res = parseAny(s, 32u, 23u, Round.Nearest)
            assertNull(res.error)
            assertEquals(U128.ZERO, res.bits)
            assertTrue(res.status.underflow(), "should indicate underflow when parsing $s")
            assertTrue(res.status.inexact(), "should indicate inexact when parsing $s")
        }
    }

    @Test
    fun longTail() {
        for (k in 1 until 1000) {
            val zeros = "0".repeat(k)
            val s = "0x1.${zeros}p0"
            val exact = parseHexExact(s, 32u, 23u)
            assertNull(exact.error)
            assertEquals(1.0f, f32FromBits(exact.bits.toUInt()))

            val s1 = "0x1.${zeros}1p0"
            val res = parseAny(s1, 32u, 23u, Round.Nearest)
            assertNull(res.error)
            if (res.status.inexact()) {
                assertEquals(1.0f, f32FromBits(res.bits.toUInt()))
            } else {
                assertTrue(1.0f < f32FromBits(res.bits.toUInt()))
            }
        }
    }

    @Test
    fun testF16() {
        val f160x1234 = doubleToF16(0x1234.toDouble()).toBits()
        val checks =
            listOf(
                Pair("0x.1234p+16", f160x1234),
                Pair("0x1.234p+12", f160x1234),
                Pair("0x12.34p+8", f160x1234),
                Pair("0x123.4p+4", f160x1234),
                Pair("0x1234p+0", f160x1234),
                Pair("0x1234.p+0", f160x1234),
                Pair("0x1234.0p+0", f160x1234),
                Pair("0x1.ffcp+15", F16Spec.max.toBits()),
                Pair("0x1.0p+1", doubleToF16(2.0).toBits()),
                Pair("0x1.0p+0", F16Spec.one.toBits()),
                Pair("0x1.ffp+8", 0x5ffcu.toUShort()),
                Pair("+0x1.ffp+8", 0x5ffcu.toUShort()),
                Pair("0x1p+0", 0x3c00u.toUShort()),
                Pair("0x1.998p-4", 0x2e66u.toUShort()),
                Pair("0x1.9p+6", 0x5640u.toUShort()),
                Pair("0x0.0p0", F16Spec.zero.toBits()),
                Pair("-0x0.0p0", F16Spec.negZero.toBits()),
                Pair("0x1.0p0", F16Spec.one.toBits()),
                Pair("0x1.998p-4", doubleToF16(0.1).toBits()),
                Pair("-0x1.998p-4", doubleToF16(-0.1).toBits()),
                Pair("0x0.123p-12", 0x0123u.toUShort()),
                Pair("0x1p-24", 0x0001u.toUShort()),
                Pair("nan", F16Spec.nan.toBits()),
                Pair("-nan", F16Spec.negNan.toBits()),
                Pair("inf", F16Spec.infinity.toBits()),
                Pair("-inf", F16Spec.negInfinity.toBits()),
            )
        for ((s, exp) in checks) {
            assertNull(roundingProperties(s))
            val act = hf16(s).toBits()
            assertEquals(exp, act, "parsing $s")
        }
    }

    @Test
    fun testMacrosF16() {
        assertEquals(0x5ffcu.toUShort(), hf16("0x1.ffp+8").toBits())
    }

    @Test
    fun testF32() {
        val f320x1234 = f32ToBits(0x1234.toFloat())
        val checks =
            listOf(
                Pair("0x.1234p+16", f320x1234),
                Pair("0x1.234p+12", f320x1234),
                Pair("0x12.34p+8", f320x1234),
                Pair("0x123.4p+4", f320x1234),
                Pair("0x1234p+0", f320x1234),
                Pair("0x1234.p+0", f320x1234),
                Pair("0x1234.0p+0", f320x1234),
                Pair("0x1.fffffep+127", f32ToBits(F32Spec.max)),
                Pair("0x1.0p+1", f32ToBits(2.0f)),
                Pair("0x1.0p+0", f32ToBits(1.0f)),
                Pair("0x1.ffep+8", 0x43fff000u),
                Pair("+0x1.ffep+8", 0x43fff000u),
                Pair("0x1p+0", 0x3f800000u),
                Pair("0x1.99999ap-4", 0x3dcccccdu),
                Pair("0x1.9p+6", 0x42c80000u),
                Pair("0x1.2d5ed2p+20", 0x4996af69u),
                Pair("-0x1.348eb8p+10", 0xc49a475cu),
                Pair("-0x1.33dcfep-33", 0xaf19ee7fu),
                Pair("0x0.0p0", f32ToBits(0.0f)),
                Pair("-0x0.0p0", f32ToBits(-0.0f)),
                Pair("0x1.0p0", f32ToBits(1.0f)),
                Pair("0x1.99999ap-4", f32ToBits(0.1f)),
                Pair("-0x1.99999ap-4", f32ToBits(-0.1f)),
                Pair("0x1.111114p-127", 0x00444445u),
                Pair("0x1.23456p-130", 0x00091a2bu),
                Pair("0x1p-149", 0x00000001u),
                Pair("nan", f32ToBits(F32Spec.nan)),
                Pair("-nan", f32ToBits(F32Spec.negNan)),
                Pair("inf", f32ToBits(F32Spec.infinity)),
                Pair("-inf", f32ToBits(F32Spec.negInfinity)),
            )
        for ((s, exp) in checks) {
            val act = f32ToBits(hf32(s))
            assertEquals(exp, act, "parsing $s")
        }
    }

    @Test
    fun testF64() {
        val f640x1234 = f64ToBits(0x1234.toDouble())
        val checks =
            listOf(
                Pair("0x.1234p+16", f640x1234),
                Pair("0x1.234p+12", f640x1234),
                Pair("0x12.34p+8", f640x1234),
                Pair("0x123.4p+4", f640x1234),
                Pair("0x1234p+0", f640x1234),
                Pair("0x1234.p+0", f640x1234),
                Pair("0x1234.0p+0", f640x1234),
                Pair("0x1.ffep+8", 0x407ffe0000000000uL),
                Pair("0x1p+0", 0x3ff0000000000000uL),
                Pair("0x1.999999999999ap-4", 0x3fb999999999999auL),
                Pair("0x1.9p+6", 0x4059000000000000uL),
                Pair("0x1.2d5ed1fe1da7bp+20", 0x4132d5ed1fe1da7buL),
                Pair("-0x1.348eb851eb852p+10", 0xc09348eb851eb852uL),
                Pair("-0x1.33dcfe54a3803p-33", 0xbde33dcfe54a3803uL),
                Pair("0x1.0p0", f64ToBits(1.0)),
                Pair("0x0.0p0", f64ToBits(0.0)),
                Pair("-0x0.0p0", f64ToBits(-0.0)),
                Pair("0x1.999999999999ap-4", f64ToBits(0.1)),
                Pair("0x1.999999999998ap-4", f64ToBits(0.1 - F64Spec.epsilon)),
                Pair("-0x1.999999999999ap-4", f64ToBits(-0.1)),
                Pair("-0x1.999999999998ap-4", f64ToBits(-0.1 + F64Spec.epsilon)),
                Pair("0x0.8000000000001p-1022", 0x0008000000000001uL),
                Pair("0x0.123456789abcdp-1022", 0x000123456789abcduL),
                Pair("0x0.0000000000002p-1022", 0x0000000000000002uL),
                Pair("nan", f64ToBits(F64Spec.nan)),
                Pair("-nan", f64ToBits(F64Spec.negNan)),
                Pair("inf", f64ToBits(F64Spec.infinity)),
                Pair("-inf", f64ToBits(F64Spec.negInfinity)),
            )
        for ((s, exp) in checks) {
            val act = f64ToBits(hf64(s))
            assertEquals(exp, act, "parsing $s")
        }
    }

    @Test
    fun testF128() {
        val f1280x1234 = f128ToBits(f64ToF128Exact(0x1234.toDouble()))
        val f128PointOne = U128(0x3ffb999999999999uL, 0x999999999999999auL)
        val f128NegPointOne = U128(0xbffb999999999999uL, 0x999999999999999auL)
        val checks =
            listOf(
                Pair("0x.1234p+16", f1280x1234),
                Pair("0x1.234p+12", f1280x1234),
                Pair("0x12.34p+8", f1280x1234),
                Pair("0x123.4p+4", f1280x1234),
                Pair("0x1234p+0", f1280x1234),
                Pair("0x1234.p+0", f1280x1234),
                Pair("0x1234.0p+0", f1280x1234),
                Pair("0x1.ffffffffffffffffffffffffffffp+16383", f128ToBits(F128Spec.max)),
                Pair("0x1.0p+1", f128ToBits(f64ToF128Exact(2.0))),
                Pair("0x1.0p+0", f128ToBits(F128Spec.one)),
                Pair("0x1.ffep+8", U128(0x4007ffe000000000uL, 0x0uL)),
                Pair("+0x1.ffep+8", U128(0x4007ffe000000000uL, 0x0uL)),
                Pair("0x1p+0", U128(0x3fff000000000000uL, 0x0uL)),
                Pair("0x1.999999999999999999999999999ap-4", f128PointOne),
                Pair("0x1.9p+6", U128(0x4005900000000000uL, 0x0uL)),
                Pair("0x0.0p0", f128ToBits(F128Spec.zero)),
                Pair("-0x0.0p0", f128ToBits(F128Spec.negZero)),
                Pair("0x1.0p0", f128ToBits(F128Spec.one)),
                Pair("0x1.999999999999999999999999999ap-4", f128PointOne),
                Pair("-0x1.999999999999999999999999999ap-4", f128NegPointOne),
                Pair("0x0.abcdef0123456789abcdef012345p-16382", U128(0xabcdef012345uL, 0x6789abcdef012345uL)),
                Pair("0x1p-16494", U128.ONE),
                Pair("nan", f128ToBits(F128Spec.nan)),
                Pair("-nan", f128ToBits(F128Spec.negNan)),
                Pair("inf", f128ToBits(F128Spec.infinity)),
                Pair("-inf", f128ToBits(F128Spec.negInfinity)),
            )
        for ((s, exp) in checks) {
            val act = f128ToBits(hf128(s))
            assertEquals(exp, act, "parsing $s")
        }
    }

    @Test
    fun testMacrosF128() {
        assertEquals(U128(0x4007ffe000000000uL, 0x0uL), f128ToBits(hf128("0x1.ffep+8")))
    }

    @Test
    fun testMacros() {
        assertEquals(0x5ffcu.toUShort(), hf16("0x1.ffp+8").toBits())
        assertEquals(0x43fff000u, f32ToBits(hf32("0x1.ffep+8")))
        assertEquals(0x407ffe0000000000uL, f64ToBits(hf64("0x1.ffep+8")))
        assertEquals(U128(0x4007ffe000000000uL, 0x0uL), f128ToBits(hf128("0x1.ffep+8")))
    }

    @Test
    fun testF16AlmostExtraPrecision() {
        hf16("0x1.ffcp+0")
    }

    @Test
    fun testF16ExtraPrecision() {
        val panic = assertFails { hf16("0x1.ffdp+0") }
        assertTrue(panic.message?.contains("the value is too precise") == true)
    }

    @Test
    fun testF16Overflow() {
        val panic = assertFails { hf16("0x1p+16") }
        assertTrue(panic.message?.contains("the value is too huge") == true)
    }

    @Test
    fun testF16Tiniest() {
        val x = hf16("0x1.p-24")
        val y = hf16("0x0.001p-12")
        val z = hf16("0x0.8p-23")
        assertEquals(x, y)
        assertEquals(x, z)
    }

    @Test
    fun testF16TooTiny() {
        val panic = assertFails { hf16("0x1.p-25") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF16AlsoTooTiny() {
        val panic = assertFails { hf16("0x0.8p-24") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF16AgainTooTiny() {
        val panic = assertFails { hf16("0x0.001p-13") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF32AlmostExtraPrecision() {
        hf32("0x1.abcdeep+0")
    }

    @Test
    fun testF32ExtraPrecision2() {
        assertFails { hf32("0x1.ffffffp+127") }
    }

    @Test
    fun testF32Overflow() {
        val panic = assertFails { hf32("0x1p+128") }
        assertTrue(panic.message?.contains("the value is too huge") == true)
    }

    @Test
    fun testF32ExtraPrecision() {
        val panic = assertFails { hf32("0x1.abcdefp+0") }
        assertTrue(panic.message?.contains("the value is too precise") == true)
    }

    @Test
    fun testF32Tiniest() {
        val x = hf32("0x1.p-149")
        val y = hf32("0x0.0000000000000001p-85")
        val z = hf32("0x0.8p-148")
        assertEquals(x, y)
        assertEquals(x, z)
    }

    @Test
    fun testF32TooTiny() {
        val panic = assertFails { hf32("0x1.p-150") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF32AlsoTooTiny() {
        val panic = assertFails { hf32("0x0.8p-149") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF32AgainTooTiny() {
        val panic = assertFails { hf32("0x0.0000000000000001p-86") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF64AlmostExtraPrecision() {
        hf64("0x1.abcdabcdabcdfp+0")
    }

    @Test
    fun testF64ExtraPrecision() {
        val panic = assertFails { hf64("0x1.abcdabcdabcdf8p+0") }
        assertTrue(panic.message?.contains("the value is too precise") == true)
    }

    @Test
    fun testF128AlmostExtraPrecision() {
        hf128("0x1.ffffffffffffffffffffffffffffp+16383")
    }

    @Test
    fun testF128ExtraPrecision() {
        val panic = assertFails { hf128("0x1.fffffffffffffffffffffffffffe8p+16383") }
        assertTrue(panic.message?.contains("the value is too precise") == true)
    }

    @Test
    fun testF128ExtraPrecisionOverflow() {
        val panic = assertFails { hf128("0x1.ffffffffffffffffffffffffffff8p+16383") }
        assertTrue(panic.message?.contains("the value is too huge") == true)
    }

    @Test
    fun testF128Overflow() {
        val panic = assertFails { hf128("0x1p+16384") }
        assertTrue(panic.message?.contains("the value is too huge") == true)
    }

    @Test
    fun testF128Tiniest() {
        val x = hf128("0x1.p-16494")
        val y = hf128("0x0.0000000000000001p-16430")
        val z = hf128("0x0.8p-16493")
        assertEquals(x, y)
        assertEquals(x, z)
    }

    @Test
    fun testF128TooTiny() {
        val panic = assertFails { hf128("0x1.p-16495") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF128AgainTooTiny() {
        val panic = assertFails { hf128("0x0.0000000000000001p-16431") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testF128AlsoTooTiny() {
        val panic = assertFails { hf128("0x0.8p-16494") }
        assertTrue(panic.message?.contains("the value is too tiny") == true)
    }

    @Test
    fun testPrintF16() {
        for (x in 0..UShort.MAX_VALUE.toInt()) {
            val f = F16.fromBits(x.toUShort())
            val s = hexf16(f)
            val fromS = hf16(s)
            if (F16Spec.isNan(f) && F16Spec.isNan(fromS)) continue
            assertEquals(f.toBits(), fromS.toBits())
        }
    }

    @Test
    fun testF16ToF32() {
        for (x in 0..UShort.MAX_VALUE.toInt()) {
            val f16 = F16.fromBits(x.toUShort())
            val s16 = hexf16(f16)
            val f32 = f16.toFloat()
            val s32 = hexf32(f32)
            val a = hf32(s16)
            val b = hf32(s32)
            val c = hf16(s32)
            if (f32.isNaN() && a.isNaN() && b.isNaN() && F16Spec.isNan(c)) continue
            assertEquals(f32ToBits(f32), f32ToBits(a))
            assertEquals(f32ToBits(f32), f32ToBits(b))
            assertEquals(f32ToBits(f32), f32ToBits(c.toFloat()))
        }
    }

    @Test
    fun spotChecks() {
        assertEquals("0x1.fffffep+127", hexf32(F32Spec.max))
        assertEquals("0x1.fffffffffffffp+1023", hexf64(F64Spec.max))
        assertEquals("-0x1.fffffep+127", hexf32(F32Spec.min))
        assertEquals("-0x1.fffffffffffffp+1023", hexf64(F64Spec.min))
        assertEquals("0x0p+0", hexf32(F32Spec.zero))
        assertEquals("0x0p+0", hexf64(F64Spec.zero))
        assertEquals("-0x0p+0", hexf32(F32Spec.negZero))
        assertEquals("-0x0p+0", hexf64(F64Spec.negZero))
        assertEquals("NaN", hexf32(F32Spec.nan))
        assertEquals("NaN", hexf64(F64Spec.nan))
        assertEquals("inf", hexf32(F32Spec.infinity))
        assertEquals("inf", hexf64(F64Spec.infinity))
        assertEquals("-inf", hexf32(F32Spec.negInfinity))
        assertEquals("-inf", hexf64(F64Spec.negInfinity))

        assertEquals("0x1.ffcp+15", hexf16(F16Spec.max))
        assertEquals("-0x1.ffcp+15", hexf16(F16Spec.min))
        assertEquals("0x0p+0", hexf16(F16Spec.zero))
        assertEquals("-0x0p+0", hexf16(F16Spec.negZero))
        assertEquals("NaN", hexf16(F16Spec.nan))
        assertEquals("inf", hexf16(F16Spec.infinity))
        assertEquals("-inf", hexf16(F16Spec.negInfinity))

        assertEquals("0x1.ffffffffffffffffffffffffffffp+16383", hexf128(F128Spec.max))
        assertEquals("-0x1.ffffffffffffffffffffffffffffp+16383", hexf128(F128Spec.min))
        assertEquals("0x0p+0", hexf128(F128Spec.zero))
        assertEquals("-0x0p+0", hexf128(F128Spec.negZero))
        assertEquals("NaN", hexf128(F128Spec.nan))
        assertEquals("inf", hexf128(F128Spec.infinity))
        assertEquals("-inf", hexf128(F128Spec.negInfinity))
    }
}
