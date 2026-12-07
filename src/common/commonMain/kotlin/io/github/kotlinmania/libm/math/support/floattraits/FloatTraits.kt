// port-lint: source math/support/float_traits.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.floattraits

import io.github.kotlinmania.libm.math.support.big.I128Spec
import io.github.kotlinmania.libm.math.support.big.U128Spec
import io.github.kotlinmania.libm.math.support.big.U256
import io.github.kotlinmania.libm.math.support.inttraits.HIntSpec
import io.github.kotlinmania.libm.math.support.inttraits.I16Spec
import io.github.kotlinmania.libm.math.support.inttraits.I32Spec
import io.github.kotlinmania.libm.math.support.inttraits.I64Spec
import io.github.kotlinmania.libm.math.support.inttraits.IntSpec
import io.github.kotlinmania.libm.math.support.inttraits.U16Spec
import io.github.kotlinmania.libm.math.support.inttraits.U32Spec
import io.github.kotlinmania.libm.math.support.inttraits.U64Spec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.libm.math.fma.fma as fmaF64
import io.github.kotlinmania.libm.math.fma.fmaf as fmaF32
import io.github.kotlinmania.libm.math.fma.fmaf128 as fmaF128
import io.github.kotlinmania.libm.math.fma.fmaf16 as fmaF16

/**
 * Trait specification for basic operations on IEEE 754 binary floating-point types.
 */
internal interface FloatSpec<F, OS, U, D> {
    val intSpec: HIntSpec<U, OS, U, D>
    val signedIntSpec: IntSpec<OS, OS, U>

    val zero: F
    val negZero: F
    val one: F
    val negOne: F
    val infinity: F
    val negInfinity: F
    val nan: F
    val negNan: F
    val max: F
    val min: F
    val epsilon: F
    val pi: F
    val negPi: F
    val fracPi2: F
    val minPositiveNormal: F

    /** The bitwidth of the float type. */
    val bits: UInt

    /** The bitwidth of the significand. */
    val sigBits: UInt

    /** The bitwidth of the exponent. */
    val expBits: UInt
        get() = bits - sigBits - 1u

    /** The saturated (maximum bitpattern) value of the exponent, shifted fully right. */
    val expSat: UInt
        get() = (1u shl expBits.toInt()) - 1u

    /** The exponent bias value. */
    val expBias: UInt
        get() = expSat shr 1

    /** Maximum unbiased exponent value. */
    val expMax: Int
        get() = expBias.toInt()

    /** Minimum NORMAL unbiased exponent value. */
    val expMin: Int
        get() = -(expMax - 1)

    /** Minimum subnormal exponent value. */
    val expMinSubnorm: Int
        get() = expMin - sigBits.toInt()

    /** A mask for the sign bit. */
    val signMask: U

    /** A mask for the significand. */
    val sigMask: U

    /** A mask for the exponent. */
    val expMask: U

    /** The implicit bit of the float format. */
    val implicitBit: U

    fun add(
        a: F,
        b: F,
    ): F

    fun sub(
        a: F,
        b: F,
    ): F

    fun mul(
        a: F,
        b: F,
    ): F

    fun div(
        a: F,
        b: F,
    ): F

    fun rem(
        a: F,
        b: F,
    ): F

    fun neg(a: F): F

    fun ieeeEq(
        a: F,
        b: F,
    ): Boolean

    fun ieeeLt(
        a: F,
        b: F,
    ): Boolean

    fun ieeeLe(
        a: F,
        b: F,
    ): Boolean

    fun ieeeGt(
        a: F,
        b: F,
    ): Boolean

    fun ieeeGe(
        a: F,
        b: F,
    ): Boolean

    fun fromSignedIntLossy(v: OS): F

    fun fromI8(v: Byte): F

    /** Returns `x` transmuted to `U`. */
    fun toBits(x: F): U

    /** Returns `x` transmuted to `OS`. */
    fun toBitsSigned(x: F): OS = intSpec.toSigned(toBits(x))

    /** Check bitwise equality. */
    fun biteq(
        x: F,
        rhs: F,
    ): Boolean = intSpec.eq(toBits(x), toBits(rhs))

    /** Checks if two floats have the same bit representation, treating any two NaNs as equal. */
    fun eqRepr(
        x: F,
        rhs: F,
    ): Boolean = if (isNan(x) && isNan(rhs)) true else biteq(x, rhs)

    /** Returns true if the value is NaN. */
    fun isNan(x: F): Boolean

    /** Returns true if the value is +inf or -inf. */
    fun isInfinite(x: F): Boolean

    /** Returns true if the sign bit is set, regardless of zero or NaN. */
    fun isSignNegative(x: F): Boolean

    /** Returns true if the sign bit is clear, regardless of zero or NaN. */
    fun isSignPositive(x: F): Boolean = !isSignNegative(x)

    /** Returns true if `x` has zero biased exponent. */
    fun isSubnormal(x: F): Boolean = intSpec.eq(intSpec.bitAnd(toBits(x), expMask), intSpec.zero)

    /** Returns the biased exponent without accounting for subnormals or zero. */
    fun ex(x: F): UInt = intSpec.toU32Lossy(intSpec.shrU32(toBits(x), sigBits)) and expSat

    /** Extract the exponent and adjust it for bias, not accounting for subnormals or zero. */
    fun expUnbiased(x: F): Int = ex(x).toInt() - expBias.toInt()

    /** Returns the significand with no implicit bit. */
    fun frac(x: F): U = intSpec.bitAnd(toBits(x), sigMask)

    /** Returns `a` transmuted back to `F`. */
    fun fromBits(a: U): F

    /** Constructs an `F` from its sign, biased exponent, and significand bits. */
    fun fromParts(
        negative: Boolean,
        exponent: UInt,
        significand: U,
    ): F {
        val sign = if (negative) intSpec.one else intSpec.zero
        return fromBits(
            intSpec.bitOr(
                intSpec.bitOr(
                    intSpec.shlU32(sign, bits - 1u),
                    intSpec.shlU32(intSpec.fromU32(exponent and expSat), sigBits),
                ),
                intSpec.bitAnd(significand, sigMask),
            ),
        )
    }

    fun abs(x: F): F = fromBits(intSpec.bitAnd(toBits(x), intSpec.bitNot(signMask)))

    fun copysign(
        x: F,
        other: F,
    ): F =
        fromBits(
            intSpec.bitOr(
                intSpec.bitAnd(toBits(x), intSpec.bitNot(signMask)),
                intSpec.bitAnd(toBits(other), signMask),
            ),
        )

    fun fma(
        x: F,
        y: F,
        z: F,
    ): F

    /** Returns `(normalized exponent, normalized significand)` for a subnormal significand. */
    fun normalize(significand: U): Pair<Int, U> {
        val shift = intSpec.leadingZeros(significand) - expBits
        return Pair(1 - shift.toInt(), intSpec.shlU32(significand, shift))
    }

    /** Returns a number that represents the sign of `x`. */
    fun signum(x: F): F = if (isNan(x)) x else copysign(one, x)
}

/**
 * Trait for floats twice the bit width of another float.
 */
internal interface DFloatSpec<D, DOS, DU, DD, H> : FloatSpec<D, DOS, DU, DD> {
    fun narrow(x: D): H
}

/**
 * Trait for floats half the bit width of another float.
 */
internal interface HFloatSpec<H, HOS, HU, HD, D, DOS, DU, DD> : FloatSpec<H, HOS, HU, HD> {
    val dFloatSpec: DFloatSpec<D, DOS, DU, DD, H>

    fun widen(x: H): D
}

/** Round a `Float` to exact IEEE 754 binary32 precision (essential on Kotlin/JS where `Float` is backed by 64-bit JS `Number`). */
internal fun f32Round(x: Float): Float = Float.fromBits(x.toRawBits())

/** `f32::from_bits` */
internal fun f32FromBits(bits: UInt): Float = Float.fromBits(bits.toInt())

/** `f32::to_bits` */
internal fun f32ToBits(x: Float): UInt = x.toRawBits().toUInt()

/** `f64::from_bits` */
internal fun f64FromBits(bits: ULong): Double = Double.fromBits(bits.toLong())

/** `f64::to_bits` */
internal fun f64ToBits(x: Double): ULong = x.toRawBits().toULong()

/** `f128::from_bits` */
internal fun f128FromBits(bits: U128): F128 = F128(bits.high, bits.low)

/** `f128::to_bits` */
internal fun f128ToBits(x: F128): U128 = U128(x.high, x.low)

/**
 * Exact lossless conversion from IEEE 754 binary16 to binary64.
 */
internal fun f16ToDouble(x: F16): Double {
    val b = x.toBits().toInt() and 0xFFFF
    val sign = (b.toULong() shr 15) and 1uL
    val exp = (b ushr 10) and 0x1F
    val mant = b and 0x03FF
    val dbits =
        when (exp) {
            0 -> {
                if (mant == 0) {
                    sign shl 63
                } else {
                    var m = mant
                    var e = -14
                    while ((m and 0x0400) == 0) {
                        m = m shl 1
                        e -= 1
                    }
                    val frac = (m and 0x03FF).toULong()
                    (sign shl 63) or ((e + 1023).toULong() shl 52) or (frac shl 42)
                }
            }
            0x1F -> {
                val payload = if (mant != 0) ((mant.toULong() shl 42) or (1uL shl 51)) else 0uL
                (sign shl 63) or (0x7FFuL shl 52) or payload
            }
            else -> {
                (sign shl 63) or ((exp - 15 + 1023).toULong() shl 52) or (mant.toULong() shl 42)
            }
        }
    return Double.fromBits(dbits.toLong())
}

/**
 * Exact IEEE 754 `roundTiesToEven` conversion from binary64 to binary16.
 */
internal fun doubleToF16(d: Double): F16 {
    val dbits = d.toRawBits().toULong()
    val sign = ((dbits shr 48) and 0x8000uL).toUInt()
    val exp64 = ((dbits shr 52) and 0x7FFuL).toInt()
    val frac64 = dbits and 0x000FFFFFFFFFFFFFuL

    if (exp64 == 0x7FF) {
        val out = if (frac64 != 0uL) sign or 0x7E00u else sign or 0x7C00u
        return F16(out.toUShort())
    }
    if (exp64 == 0 && frac64 == 0uL) {
        return F16(sign.toUShort())
    }
    if (exp64 == 0) {
        // Any Double subnormal has unbiased exponent <= -1022 < -25, rounding to signed zero in binary16.
        return F16(sign.toUShort())
    }

    val e = exp64 - 1023
    if (e > 15) {
        return F16((sign or 0x7C00u).toUShort())
    }
    if (e < -25) {
        return F16(sign.toUShort())
    }

    val sig53 = (1uL shl 52) or frac64
    if (e >= -14) {
        val q = (sig53 shr 42).toUInt()
        val rem = sig53 and ((1uL shl 42) - 1uL)
        val half = 1uL shl 41
        val roundUp = rem > half || (rem == half && (q and 1u) != 0u)
        var m = q + (if (roundUp) 1u else 0u)
        var exp16 = (e + 15).toUInt()
        if (m == 2048u) {
            m = 0u
            exp16 += 1u
        } else {
            m = m and 0x03FFu
        }
        return F16((sign or (exp16 shl 10) or m).toUShort())
    } else {
        // -25 <= e <= -15: shift in 43..53
        val shift = 28 - e
        val q = if (shift >= 53) 0u else (sig53 shr shift).toUInt()
        val rem = if (shift >= 53) sig53 else (sig53 and ((1uL shl shift) - 1uL))
        val half = 1uL shl (shift - 1)
        val roundUp = rem > half || (rem == half && (q and 1u) != 0u)
        val m = q + (if (roundUp) 1u else 0u)
        return F16((sign or m).toUShort())
    }
}

/**
 * Exact IEEE 754 `roundTiesToEven` conversion from binary32 to binary16.
 */
internal fun floatToF16(f: Float): F16 = doubleToF16(f.toDouble())

internal object F16Spec : HFloatSpec<F16, Short, UShort, UInt, Float, Int, UInt, ULong> {
    override val intSpec: HIntSpec<UShort, Short, UShort, UInt> = U16Spec
    override val signedIntSpec: IntSpec<Short, Short, UShort> = I16Spec
    override val dFloatSpec: DFloatSpec<Float, Int, UInt, ULong, F16> get() = F32DFloatSpec

    override val bits: UInt = 16u
    override val sigBits: UInt = 10u
    override val signMask: UShort = 0x8000u
    override val sigMask: UShort = 0x03FFu
    override val expMask: UShort = 0x7C00u
    override val implicitBit: UShort = 0x0400u

    override val zero: F16 = F16(0x0000u)
    override val negZero: F16 = F16(0x8000u)
    override val one: F16 = F16(0x3C00u)
    override val negOne: F16 = F16(0xBC00u)
    override val infinity: F16 = F16(0x7C00u)
    override val negInfinity: F16 = F16(0xFC00u)
    override val nan: F16 = F16(0x7E00u)
    override val negNan: F16 = F16(0xFE00u)
    override val min: F16 = F16(0xFBFFu)
    override val max: F16 = F16(0x7BFFu)
    override val epsilon: F16 = F16(0x1400u) // 2^-10
    override val minPositiveNormal: F16 = F16(0x0400u)
    override val pi: F16 = F16(0x4248u)
    override val negPi: F16 = F16(0xC248u)
    override val fracPi2: F16 = F16(0x3E48u)

    override fun add(
        a: F16,
        b: F16,
    ): F16 = doubleToF16(f16ToDouble(a) + f16ToDouble(b))

    override fun sub(
        a: F16,
        b: F16,
    ): F16 = doubleToF16(f16ToDouble(a) - f16ToDouble(b))

    override fun mul(
        a: F16,
        b: F16,
    ): F16 = doubleToF16(f16ToDouble(a) * f16ToDouble(b))

    override fun div(
        a: F16,
        b: F16,
    ): F16 = doubleToF16(f16ToDouble(a) / f16ToDouble(b))

    override fun rem(
        a: F16,
        b: F16,
    ): F16 = doubleToF16(f16ToDouble(a) % f16ToDouble(b))

    override fun neg(a: F16): F16 = F16((a.toBits().toInt() xor 0x8000).toUShort())

    override fun ieeeEq(
        a: F16,
        b: F16,
    ): Boolean = f16ToDouble(a) == f16ToDouble(b)

    override fun ieeeLt(
        a: F16,
        b: F16,
    ): Boolean = f16ToDouble(a) < f16ToDouble(b)

    override fun ieeeLe(
        a: F16,
        b: F16,
    ): Boolean = f16ToDouble(a) <= f16ToDouble(b)

    override fun ieeeGt(
        a: F16,
        b: F16,
    ): Boolean = f16ToDouble(a) > f16ToDouble(b)

    override fun ieeeGe(
        a: F16,
        b: F16,
    ): Boolean = f16ToDouble(a) >= f16ToDouble(b)

    override fun fromSignedIntLossy(v: Short): F16 = doubleToF16(v.toDouble())

    override fun fromI8(v: Byte): F16 = doubleToF16(v.toDouble())

    override fun toBits(x: F16): UShort = x.toBits()

    override fun isNan(x: F16): Boolean {
        val b = x.toBits().toInt() and 0x7FFF
        return b > 0x7C00
    }

    override fun isInfinite(x: F16): Boolean = (x.toBits().toInt() and 0x7FFF) == 0x7C00

    override fun isSignNegative(x: F16): Boolean = (x.toBits().toInt() and 0x8000) != 0

    override fun fromBits(a: UShort): F16 = F16(a)

    override fun fma(
        x: F16,
        y: F16,
        z: F16,
    ): F16 = fmaF16(x, y, z)

    override fun widen(x: F16): Float = x.toFloat()
}

internal object F32DFloatSpec : DFloatSpec<Float, Int, UInt, ULong, F16>, FloatSpec<Float, Int, UInt, ULong> by F32Spec {
    override fun narrow(x: Float): F16 = floatToF16(x)
}

internal object F32Spec : HFloatSpec<Float, Int, UInt, ULong, Double, Long, ULong, U128> {
    override val intSpec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val signedIntSpec: IntSpec<Int, Int, UInt> = I32Spec
    override val dFloatSpec: DFloatSpec<Double, Long, ULong, U128, Float> get() = F64DFloatSpec

    override val bits: UInt = 32u
    override val sigBits: UInt = 23u
    override val signMask: UInt = 0x80000000u
    override val sigMask: UInt = 0x007FFFFFu
    override val expMask: UInt = 0x7F800000u
    override val implicitBit: UInt = 0x00800000u

    override val zero: Float = 0.0f
    override val negZero: Float = -0.0f
    override val one: Float = 1.0f
    override val negOne: Float = -1.0f
    override val infinity: Float = Float.POSITIVE_INFINITY
    override val negInfinity: Float = Float.NEGATIVE_INFINITY
    override val nan: Float get() = f32FromBits(0x7FC00000u)
    override val negNan: Float get() = f32FromBits(0xFFC00000u)
    override val min: Float = f32FromBits(0xFF7FFFFFu)
    override val max: Float = f32FromBits(0x7F7FFFFFu)
    override val epsilon: Float = f32FromBits(0x34000000u) // 2^-23
    override val minPositiveNormal: Float = f32FromBits(0x00800000u)
    override val pi: Float = f32FromBits(0x40490FDBu)
    override val negPi: Float = f32FromBits(0xC0490FDBu)
    override val fracPi2: Float = f32FromBits(0x3FC90FDBu)

    override fun add(
        a: Float,
        b: Float,
    ): Float = f32Round(a + b)

    override fun sub(
        a: Float,
        b: Float,
    ): Float = f32Round(a - b)

    override fun mul(
        a: Float,
        b: Float,
    ): Float = f32Round(a * b)

    override fun div(
        a: Float,
        b: Float,
    ): Float = f32Round(a / b)

    override fun rem(
        a: Float,
        b: Float,
    ): Float = f32Round(a % b)

    override fun neg(a: Float): Float = -a

    override fun ieeeEq(
        a: Float,
        b: Float,
    ): Boolean = !a.isNaN() && !b.isNaN() && (a.toRawBits() == b.toRawBits() || ((a.toRawBits() or b.toRawBits()) and 0x7FFFFFFF) == 0)

    override fun ieeeLt(
        a: Float,
        b: Float,
    ): Boolean = a < b

    override fun ieeeLe(
        a: Float,
        b: Float,
    ): Boolean = a <= b

    override fun ieeeGt(
        a: Float,
        b: Float,
    ): Boolean = a > b

    override fun ieeeGe(
        a: Float,
        b: Float,
    ): Boolean = a >= b

    override fun fromSignedIntLossy(v: Int): Float = f32Round(v.toFloat())

    override fun fromI8(v: Byte): Float = f32Round(v.toFloat())

    override fun toBits(x: Float): UInt = f32ToBits(x)

    override fun isNan(x: Float): Boolean = x.isNaN()

    override fun isInfinite(x: Float): Boolean = x.isInfinite()

    override fun isSignNegative(x: Float): Boolean = (f32ToBits(x) and signMask) != 0u

    override fun fromBits(a: UInt): Float = f32FromBits(a)

    override fun fma(
        x: Float,
        y: Float,
        z: Float,
    ): Float = fmaF32(x, y, z)

    override fun widen(x: Float): Double = x.toDouble()
}

internal object F64DFloatSpec : DFloatSpec<Double, Long, ULong, U128, Float>, FloatSpec<Double, Long, ULong, U128> by F64Spec {
    override fun narrow(x: Double): Float = f32Round(x.toFloat())
}

internal object F64Spec : HFloatSpec<Double, Long, ULong, U128, F128, I128, U128, U256> {
    override val intSpec: HIntSpec<ULong, Long, ULong, U128> = U64Spec
    override val signedIntSpec: IntSpec<Long, Long, ULong> = I64Spec
    override val dFloatSpec: DFloatSpec<F128, I128, U128, U256, Double> get() = F128Spec

    override val bits: UInt = 64u
    override val sigBits: UInt = 52u
    override val signMask: ULong = 0x8000000000000000uL
    override val sigMask: ULong = 0x000FFFFFFFFFFFFFuL
    override val expMask: ULong = 0x7FF0000000000000uL
    override val implicitBit: ULong = 0x0010000000000000uL

    override val zero: Double = 0.0
    override val negZero: Double = -0.0
    override val one: Double = 1.0
    override val negOne: Double = -1.0
    override val infinity: Double = Double.POSITIVE_INFINITY
    override val negInfinity: Double = Double.NEGATIVE_INFINITY
    override val nan: Double get() = f64FromBits(0x7FF8000000000000uL)
    override val negNan: Double get() = f64FromBits(0xFFF8000000000000uL)
    override val min: Double = f64FromBits(0xFFEFFFFFFFFFFFFFuL)
    override val max: Double = f64FromBits(0x7FEFFFFFFFFFFFFFuL)
    override val epsilon: Double = f64FromBits(0x3CB0000000000000uL) // 2^-52
    override val minPositiveNormal: Double = f64FromBits(0x0010000000000000uL)
    override val pi: Double = f64FromBits(0x400921FB54442D18uL)
    override val negPi: Double = f64FromBits(0xC00921FB54442D18uL)
    override val fracPi2: Double = f64FromBits(0x3FF921FB54442D18uL)

    override fun add(
        a: Double,
        b: Double,
    ): Double = a + b

    override fun sub(
        a: Double,
        b: Double,
    ): Double = a - b

    override fun mul(
        a: Double,
        b: Double,
    ): Double = a * b

    override fun div(
        a: Double,
        b: Double,
    ): Double = a / b

    override fun rem(
        a: Double,
        b: Double,
    ): Double = a % b

    override fun neg(a: Double): Double = -a

    override fun ieeeEq(
        a: Double,
        b: Double,
    ): Boolean =
        !a.isNaN() &&
            !b.isNaN() &&
            (a.toRawBits() == b.toRawBits() || ((a.toRawBits() or b.toRawBits()) and Long.MAX_VALUE) == 0L)

    override fun ieeeLt(
        a: Double,
        b: Double,
    ): Boolean = a < b

    override fun ieeeLe(
        a: Double,
        b: Double,
    ): Boolean = a <= b

    override fun ieeeGt(
        a: Double,
        b: Double,
    ): Boolean = a > b

    override fun ieeeGe(
        a: Double,
        b: Double,
    ): Boolean = a >= b

    override fun fromSignedIntLossy(v: Long): Double = v.toDouble()

    override fun fromI8(v: Byte): Double = v.toDouble()

    override fun toBits(x: Double): ULong = f64ToBits(x)

    override fun isNan(x: Double): Boolean = x.isNaN()

    override fun isInfinite(x: Double): Boolean = x.isInfinite()

    override fun isSignNegative(x: Double): Boolean = (f64ToBits(x) and signMask) != 0uL

    override fun fromBits(a: ULong): Double = f64FromBits(a)

    override fun fma(
        x: Double,
        y: Double,
        z: Double,
    ): Double = fmaF64(x, y, z)

    override fun widen(x: Double): F128 = f64ToF128Exact(x)
}

// ============================================================================
// IEEE 754 binary128 soft-float operations
// ============================================================================

private val F128_SIGN_MASK: U128 = U128(0x8000000000000000uL, 0uL)
private val F128_EXP_MASK: U128 = U128(0x7FFF000000000000uL, 0uL)
private val F128_SIG_MASK: U128 = U128(0x0000FFFFFFFFFFFFuL, ULong.MAX_VALUE)
private val F128_IMPLICIT_BIT: U128 = U128(0x0001000000000000uL, 0uL)
private val F128_BIT_115: U128 = U128(0x0008000000000000uL, 0uL)
private val F128_BIT_116: U128 = U128(0x0010000000000000uL, 0uL)
private val F128_BIT_113: U128 = U128(0x0002000000000000uL, 0uL)
private val F128_QNAN: F128 = F128(0x7FFF800000000000uL, 0uL)

private fun shrStickyU128(
    x: U128,
    shift: Int,
): U128 {
    if (shift <= 0) return x
    if (shift >= 128) return if (x != U128.ZERO) U128.ONE else U128.ZERO
    val shifted = x shr shift
    val rem = x shl (128 - shift)
    return if (rem != U128.ZERO) shifted or U128.ONE else shifted
}

private fun shrStickyU256ToU128(
    x: U256,
    shift: Int,
): U128 {
    val shifted = x shr shift.toUInt()
    val back = shifted shl shift.toUInt()
    val sticky = if (back != x) U128.ONE else U128.ZERO
    return shifted.lo or sticky
}

private data class UnpackedF128(
    val sign: Boolean,
    val exp: Int,
    val sig: U128,
)

private fun unpackFiniteNonZeroF128(x: F128): UnpackedF128 {
    val sign = (x.high shr 63) != 0uL
    val expField = ((x.high shr 48) and 0x7FFFuL).toInt()
    val frac = U128(x.high and 0x0000FFFFFFFFFFFFuL, x.low)
    return if (expField == 0) {
        val lz = U128Spec.leadingZeros(frac).toInt()
        val shift = lz - 15
        UnpackedF128(sign = sign, exp = 1 - shift, sig = frac shl shift)
    } else {
        UnpackedF128(sign = sign, exp = expField, sig = frac or F128_IMPLICIT_BIT)
    }
}

private fun packF128(
    sign: Boolean,
    rawExp: Int,
    rawSig3: U128,
): F128 {
    val signHi = if (sign) 0x8000000000000000uL else 0uL
    if (rawExp >= 0x7FFF) {
        return F128(signHi or 0x7FFF000000000000uL, 0uL)
    }
    var exp = rawExp
    var sig3 = rawSig3
    if (exp <= 0) {
        val shift = 1 - exp
        sig3 = shrStickyU128(sig3, shift)
        exp = 0
    }
    val grs = (sig3.low and 7uL).toInt()
    val q = sig3 shr 3
    val roundUp = grs > 4 || (grs == 4 && (q.low and 1uL) != 0uL)
    var mant = if (roundUp) q + U128.ONE else q
    if (exp == 0) {
        if ((mant and F128_IMPLICIT_BIT) != U128.ZERO) {
            exp = 1
            mant = mant and F128_SIG_MASK
        }
    } else if (mant >= F128_BIT_113) {
        mant = mant shr 1
        exp += 1
        if (exp >= 0x7FFF) {
            return F128(signHi or 0x7FFF000000000000uL, 0uL)
        }
    }
    val hi = signHi or (exp.toULong() shl 48) or (mant.high and 0x0000FFFFFFFFFFFFuL)
    return F128(hi, mant.low)
}

private fun f128IsZero(x: F128): Boolean = ((x.high and 0x7FFFFFFFFFFFFFFFuL) or x.low) == 0uL

internal fun f64ToF128Exact(d: Double): F128 {
    val dbits = d.toRawBits().toULong()
    val sign = (dbits shr 63) and 1uL
    val signHi = sign shl 63
    val exp11 = ((dbits shr 52) and 0x7FFuL).toInt()
    val frac52 = dbits and 0x000FFFFFFFFFFFFFuL
    if (exp11 == 0) {
        if (frac52 == 0uL) return F128(signHi, 0uL)
        val lz = frac52.countLeadingZeroBits() - 11 // 1..52
        val norm = (frac52 shl lz) and 0x000FFFFFFFFFFFFFuL
        val exp15 = (1 - lz - 1023 + 16383).toULong()
        return F128(signHi or (exp15 shl 48) or (norm shr 4), (norm and 0xFuL) shl 60)
    }
    if (exp11 == 0x7FF) {
        val nanPayload = if (frac52 != 0uL) (0x0000800000000000uL or (frac52 shr 4)) else 0uL
        val nanLo = if (frac52 != 0uL) ((frac52 and 0xFuL) shl 60) else 0uL
        return F128(signHi or 0x7FFF000000000000uL or nanPayload, nanLo)
    }
    val exp15 = (exp11 - 1023 + 16383).toULong()
    return F128(signHi or (exp15 shl 48) or (frac52 shr 4), (frac52 and 0xFuL) shl 60)
}

internal fun f128ToF64RoundEven(x: F128): Double {
    val sign = (x.high shr 63) and 1uL
    val signHi = sign shl 63
    if (F128Spec.isNan(x)) {
        return Double.fromBits((signHi or 0x7FF8000000000000uL).toLong())
    }
    if (F128Spec.isInfinite(x)) {
        return Double.fromBits((signHi or 0x7FF0000000000000uL).toLong())
    }
    if (f128IsZero(x)) {
        return Double.fromBits(signHi.toLong())
    }
    val u = unpackFiniteNonZeroF128(x)
    val e = u.exp - 16383 // unbiased exponent
    if (e > 1023) {
        return Double.fromBits((signHi or 0x7FF0000000000000uL).toLong())
    }
    if (e < -1075) {
        return Double.fromBits(signHi.toLong())
    }
    // u.sig has MSB at bit 112. Shift right with sticky so we have 53 bits + 3 GRS bits (MSB at bit 55).
    var sig56 = shrStickyU128(u.sig, 112 - 55).low
    var exp11 = e + 1023
    if (exp11 <= 0) {
        val subShift = 1 - exp11
        val shifted = if (subShift >= 64) 0uL else (sig56 shr subShift)
        val sticky = if (subShift >= 64) (if (sig56 != 0uL) 1uL else 0uL) else (if ((sig56 shl (64 - subShift)) != 0uL) 1uL else 0uL)
        sig56 = shifted or sticky
        exp11 = 0
    }
    val grs = (sig56 and 7uL).toInt()
    val q = sig56 shr 3
    val roundUp = grs > 4 || (grs == 4 && (q and 1uL) != 0uL)
    var mant = if (roundUp) q + 1uL else q
    if (exp11 == 0) {
        if ((mant and (1uL shl 52)) != 0uL) {
            exp11 = 1
            mant = mant and 0x000FFFFFFFFFFFFFuL
        }
    } else if (mant >= (1uL shl 53)) {
        mant = mant shr 1
        exp11 += 1
        if (exp11 >= 0x7FF) {
            return Double.fromBits((signHi or 0x7FF0000000000000uL).toLong())
        }
    }
    return Double.fromBits((signHi or (exp11.toULong() shl 52) or (mant and 0x000FFFFFFFFFFFFFuL)).toLong())
}

private fun f128Add(
    a: F128,
    b: F128,
): F128 {
    if (F128Spec.isNan(a) || F128Spec.isNan(b)) return F128_QNAN
    val aInf = F128Spec.isInfinite(a)
    val bInf = F128Spec.isInfinite(b)
    if (aInf || bInf) {
        if (aInf && bInf && F128Spec.isSignNegative(a) != F128Spec.isSignNegative(b)) return F128_QNAN
        return if (aInf) a else b
    }
    val aZero = f128IsZero(a)
    val bZero = f128IsZero(b)
    if (aZero && bZero) {
        return if (F128Spec.isSignNegative(a) && F128Spec.isSignNegative(b)) F128Spec.negZero else F128Spec.zero
    }
    if (aZero) return b
    if (bZero) return a

    val ua = unpackFiniteNonZeroF128(a)
    val ub = unpackFiniteNonZeroF128(b)
    val ma3 = ua.sig shl 3
    val mb3 = ub.sig shl 3
    val aLarger = ua.exp > ub.exp || (ua.exp == ub.exp && ma3 >= mb3)
    val s1 = if (aLarger) ua.sign else ub.sign
    var e1 = if (aLarger) ua.exp else ub.exp
    val m1 = if (aLarger) ma3 else mb3
    val s2 = if (aLarger) ub.sign else ua.sign
    val e2 = if (aLarger) ub.exp else ua.exp
    val m2 = shrStickyU128(if (aLarger) mb3 else ma3, e1 - e2)

    if (s1 == s2) {
        var sum = m1 + m2
        if ((sum and F128_BIT_116) != U128.ZERO) {
            sum = shrStickyU128(sum, 1)
            e1 += 1
        }
        return packF128(s1, e1, sum)
    } else {
        var diff = m1 - m2
        if (diff == U128.ZERO) return F128Spec.zero
        val lz = U128Spec.leadingZeros(diff).toInt()
        if (lz > 12) {
            val shift = lz - 12
            diff = diff shl shift
            e1 -= shift
        } else if (lz < 12) {
            val shift = 12 - lz
            diff = shrStickyU128(diff, shift)
            e1 += shift
        }
        return packF128(s1, e1, diff)
    }
}

private fun f128Mul(
    a: F128,
    b: F128,
): F128 {
    if (F128Spec.isNan(a) || F128Spec.isNan(b)) return F128_QNAN
    val sign = F128Spec.isSignNegative(a) != F128Spec.isSignNegative(b)
    val signHi = if (sign) 0x8000000000000000uL else 0uL
    val aInf = F128Spec.isInfinite(a)
    val bInf = F128Spec.isInfinite(b)
    val aZero = f128IsZero(a)
    val bZero = f128IsZero(b)
    if ((aInf && bZero) || (aZero && bInf)) return F128_QNAN
    if (aInf || bInf) return F128(signHi or 0x7FFF000000000000uL, 0uL)
    if (aZero || bZero) return F128(signHi, 0uL)

    val ua = unpackFiniteNonZeroF128(a)
    val ub = unpackFiniteNonZeroF128(b)
    val prod = U128Spec.zeroWidenMul(ua.sig, ub.sig)
    val bit225 = U128(1uL shl 33, 0uL) // bit 97 of prod.hi == bit 225 of U256
    return if ((prod.hi and bit225) != U128.ZERO) {
        val sig3 = shrStickyU256ToU128(prod, 110)
        packF128(sign, ua.exp + ub.exp - 16383 + 1, sig3)
    } else {
        val sig3 = shrStickyU256ToU128(prod, 109)
        packF128(sign, ua.exp + ub.exp - 16383, sig3)
    }
}

private fun f128Div(
    a: F128,
    b: F128,
): F128 {
    if (F128Spec.isNan(a) || F128Spec.isNan(b)) return F128_QNAN
    val sign = F128Spec.isSignNegative(a) != F128Spec.isSignNegative(b)
    val signHi = if (sign) 0x8000000000000000uL else 0uL
    val aInf = F128Spec.isInfinite(a)
    val bInf = F128Spec.isInfinite(b)
    val aZero = f128IsZero(a)
    val bZero = f128IsZero(b)
    if ((aInf && bInf) || (aZero && bZero)) return F128_QNAN
    if (aInf || bZero) return F128(signHi or 0x7FFF000000000000uL, 0uL)
    if (aZero || bInf) return F128(signHi, 0uL)

    val ua = unpackFiniteNonZeroF128(a)
    val ub = unpackFiniteNonZeroF128(b)
    var r = ua.sig
    var exp = ua.exp - ub.exp + 16383
    if (r < ub.sig) {
        r = r shl 1
        exp -= 1
    }
    var qHi = 1uL shl (115 - 64)
    var qLo = 0uL
    r -= ub.sig
    for (bit in 114 downTo 0) {
        r = r shl 1
        if (r >= ub.sig) {
            r -= ub.sig
            if (bit >= 64) {
                qHi = qHi or (1uL shl (bit - 64))
            } else {
                qLo = qLo or (1uL shl bit)
            }
        }
    }
    if (r != U128.ZERO) {
        qLo = qLo or 1uL
    }
    return packF128(sign, exp, U128(qHi, qLo))
}

private fun f128FromI128Lossy(v: I128): F128 {
    if (v == I128.ZERO) return F128Spec.zero
    val neg = v.high < 0L
    val mag = if (neg) (-v).toU128() else v.toU128()
    val lz = U128Spec.leadingZeros(mag).toInt()
    val msb = 127 - lz
    val exp = 16383 + msb
    val sig3 = if (msb <= 115) mag shl (115 - msb) else shrStickyU128(mag, msb - 115)
    return packF128(neg, exp, sig3)
}

private fun f128CompareFiniteOrInf(
    a: F128,
    b: F128,
): Int {
    if (f128IsZero(a) && f128IsZero(b)) return 0
    val na = F128Spec.isSignNegative(a)
    val nb = F128Spec.isSignNegative(b)
    if (na != nb) return if (na) -1 else 1
    val ua = U128(a.high and 0x7FFFFFFFFFFFFFFFuL, a.low)
    val ub = U128(b.high and 0x7FFFFFFFFFFFFFFFuL, b.low)
    val magCmp = ua.compareTo(ub)
    return if (na) -magCmp else magCmp
}

internal object F128Spec : DFloatSpec<F128, I128, U128, U256, Double> {
    override val intSpec: HIntSpec<U128, I128, U128, U256> = U128Spec
    override val signedIntSpec: IntSpec<I128, I128, U128> = I128Spec

    override val bits: UInt = 128u
    override val sigBits: UInt = 112u
    override val signMask: U128 = F128_SIGN_MASK
    override val sigMask: U128 = F128_SIG_MASK
    override val expMask: U128 = F128_EXP_MASK
    override val implicitBit: U128 = F128_IMPLICIT_BIT

    override val zero: F128 = F128(0x0000000000000000uL, 0x0000000000000000uL)
    override val negZero: F128 = F128(0x8000000000000000uL, 0x0000000000000000uL)
    override val one: F128 = F128(0x3FFF000000000000uL, 0x0000000000000000uL)
    override val negOne: F128 = F128(0xBFFF000000000000uL, 0x0000000000000000uL)
    override val infinity: F128 = F128(0x7FFF000000000000uL, 0x0000000000000000uL)
    override val negInfinity: F128 = F128(0xFFFF000000000000uL, 0x0000000000000000uL)
    override val nan: F128 = F128_QNAN
    override val negNan: F128 = F128(0xFFFF800000000000uL, 0x0000000000000000uL)
    override val min: F128 = F128(0xFFFEFFFFFFFFFFFFuL, 0xFFFFFFFFFFFFFFFFuL)
    override val max: F128 = F128(0x7FFEFFFFFFFFFFFFuL, 0xFFFFFFFFFFFFFFFFuL)
    override val epsilon: F128 = F128(0x3F8F000000000000uL, 0x0000000000000000uL) // 2^-112
    override val minPositiveNormal: F128 = F128(0x0001000000000000uL, 0x0000000000000000uL)
    override val pi: F128 = F128(0x4000921FB54442D1uL, 0x8469898CC51701B8uL)
    override val negPi: F128 = F128(0xC000921FB54442D1uL, 0x8469898CC51701B8uL)
    override val fracPi2: F128 = F128(0x3FFF921FB54442D1uL, 0x8469898CC51701B8uL)

    override fun add(
        a: F128,
        b: F128,
    ): F128 = f128Add(a, b)

    override fun sub(
        a: F128,
        b: F128,
    ): F128 = f128Add(a, neg(b))

    override fun mul(
        a: F128,
        b: F128,
    ): F128 = f128Mul(a, b)

    override fun div(
        a: F128,
        b: F128,
    ): F128 = f128Div(a, b)

    override fun rem(
        a: F128,
        b: F128,
    ): F128 =
        io.github.kotlinmania.libm.math.generic.fmod
            .fmod(a, b)

    override fun neg(a: F128): F128 = F128(a.high xor 0x8000000000000000uL, a.low)

    override fun ieeeEq(
        a: F128,
        b: F128,
    ): Boolean = !isNan(a) && !isNan(b) && (biteq(a, b) || (f128IsZero(a) && f128IsZero(b)))

    override fun ieeeLt(
        a: F128,
        b: F128,
    ): Boolean = !isNan(a) && !isNan(b) && f128CompareFiniteOrInf(a, b) < 0

    override fun ieeeLe(
        a: F128,
        b: F128,
    ): Boolean = !isNan(a) && !isNan(b) && f128CompareFiniteOrInf(a, b) <= 0

    override fun ieeeGt(
        a: F128,
        b: F128,
    ): Boolean = !isNan(a) && !isNan(b) && f128CompareFiniteOrInf(a, b) > 0

    override fun ieeeGe(
        a: F128,
        b: F128,
    ): Boolean = !isNan(a) && !isNan(b) && f128CompareFiniteOrInf(a, b) >= 0

    override fun fromSignedIntLossy(v: I128): F128 = f128FromI128Lossy(v)

    override fun fromI8(v: Byte): F128 = f128FromI128Lossy(I128.fromByte(v))

    override fun toBits(x: F128): U128 = f128ToBits(x)

    override fun isNan(x: F128): Boolean {
        val exp = (x.high shr 48) and 0x7FFFuL
        return exp == 0x7FFFuL && ((x.high and 0x0000FFFFFFFFFFFFuL) != 0uL || x.low != 0uL)
    }

    override fun isInfinite(x: F128): Boolean {
        val exp = (x.high shr 48) and 0x7FFFuL
        return exp == 0x7FFFuL && (x.high and 0x0000FFFFFFFFFFFFuL) == 0uL && x.low == 0uL
    }

    override fun isSignNegative(x: F128): Boolean = (x.high shr 63) != 0uL

    override fun fromBits(a: U128): F128 = f128FromBits(a)

    override fun fma(
        x: F128,
        y: F128,
        z: F128,
    ): F128 = fmaF128(x, y, z)

    override fun narrow(x: F128): Double = f128ToF64RoundEven(x)
}
