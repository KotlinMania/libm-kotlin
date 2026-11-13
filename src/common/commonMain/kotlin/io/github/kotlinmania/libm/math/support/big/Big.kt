// port-lint: source math/support/big.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.big

import io.github.kotlinmania.libm.math.support.inttraits.DIntSpec
import io.github.kotlinmania.libm.math.support.inttraits.HIntSpec
import io.github.kotlinmania.libm.math.support.inttraits.IntSpec
import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128

private val U128_LO_MASK: U128 = U128(0uL, ULong.MAX_VALUE)

/**
 * A 256-bit unsigned integer represented as two 128-bit native-endian limbs.
 */
internal data class U256(
    internal val lo: U128,
    internal val hi: U128,
) {
    /** Reinterpret as a signed integer. */
    internal fun signed(): I256 = I256(lo = lo, hi = hi)

    internal infix fun or(rhs: U256): U256 = U256(lo = lo or rhs.lo, hi = hi or rhs.hi)

    internal infix fun and(rhs: U256): U256 = U256(lo = lo and rhs.lo, hi = hi and rhs.hi)

    internal fun inv(): U256 = U256(lo = lo.inv(), hi = hi.inv())

    internal operator fun plus(rhs: U256): U256 {
        val newLo = lo + rhs.lo
        val carry = if (newLo < lo) U128.ONE else U128.ZERO
        val newHi = hi + carry + rhs.hi
        return U256(lo = newLo, hi = newHi)
    }

    internal operator fun minus(rhs: U256): U256 {
        val borrow = if (lo < rhs.lo) U128.ONE else U128.ZERO
        return U256(lo = lo - rhs.lo, hi = hi - rhs.hi - borrow)
    }

    internal infix fun shl(rhs: UInt): U256 {
        if (rhs >= BITS) return ZERO
        if (rhs == 0u) return this
        val n = rhs.toInt()
        return if (n < 128) {
            U256(
                lo = lo shl n,
                hi = (hi shl n) or (lo shr (128 - n)),
            )
        } else {
            U256(
                lo = U128.ZERO,
                hi = lo shl (n - 128),
            )
        }
    }

    internal infix fun shr(rhs: UInt): U256 {
        if (rhs >= BITS) return ZERO
        if (rhs == 0u) return this
        val n = rhs.toInt()
        return if (n < 128) {
            U256(
                lo = (lo shr n) or (hi shl (128 - n)),
                hi = hi shr n,
            )
        } else {
            U256(
                lo = hi shr (n - 128),
                hi = U128.ZERO,
            )
        }
    }

    internal operator fun compareTo(other: U256): Int {
        val hc = hi.compareTo(other.hi)
        return if (hc != 0) hc else lo.compareTo(other.lo)
    }

    internal companion object {
        internal const val SIGNED: Boolean = false
        internal const val BITS: UInt = 256u
        internal val ZERO: U256 = U256(lo = U128.ZERO, hi = U128.ZERO)
        internal val ONE: U256 = U256(lo = U128.ONE, hi = U128.ZERO)
        internal val MIN: U256 = ZERO
        internal val MAX: U256 = U256(lo = U128.MAX, hi = U128.MAX)
    }
}

/**
 * A 256-bit signed integer represented as two 128-bit native-endian limbs.
 */
internal data class I256(
    internal val lo: U128,
    internal val hi: U128,
) {
    /** Reinterpret as an unsigned integer. */
    internal fun unsigned(): U256 = U256(lo = lo, hi = hi)

    internal infix fun or(rhs: I256): I256 = I256(lo = lo or rhs.lo, hi = hi or rhs.hi)

    internal fun inv(): I256 = I256(lo = lo.inv(), hi = hi.inv())

    internal infix fun shl(rhs: UInt): I256 = (unsigned() shl rhs).signed()

    internal companion object {
        internal const val SIGNED: Boolean = false
        internal const val BITS: UInt = 256u
        internal val ZERO: I256 = I256(lo = U128.ZERO, hi = U128.ZERO)
        internal val ONE: I256 = I256(lo = U128.ONE, hi = U128.ZERO)
        internal val MIN: I256 = I256(lo = U128.ZERO, hi = U128(1uL shl 63, 0uL))
        internal val MAX: I256 = I256(lo = U128.MAX, hi = U128.MAX shl 1)
    }
}

internal object U256DIntSpec : DIntSpec<U256, U128> {
    override val signed: Boolean = false
    override val bits: UInt = 256u
    override val zero: U256 = U256.ZERO
    override val one: U256 = U256.ONE
    override val min: U256 = U256.MIN
    override val max: U256 = U256.MAX
    override fun bitOr(a: U256, b: U256): U256 = a or b
    override fun bitNot(a: U256): U256 = a.inv()
    override fun shlU32(a: U256, n: UInt): U256 = a shl n
    override fun lo(a: U256): U128 = a.lo
    override fun hi(a: U256): U128 = a.hi
    override fun fromLoHi(lo: U128, hi: U128): U256 = U256(lo = lo, hi = hi)
}

internal object I256DIntSpec : DIntSpec<I256, I128> {
    override val signed: Boolean = false
    override val bits: UInt = 256u
    override val zero: I256 = I256.ZERO
    override val one: I256 = I256.ONE
    override val min: I256 = I256.MIN
    override val max: I256 = I256.MAX
    override fun bitOr(a: I256, b: I256): I256 = a or b
    override fun bitNot(a: I256): I256 = a.inv()
    override fun shlU32(a: I256, n: UInt): I256 = a shl n
    override fun lo(a: I256): I128 = a.lo.toI128()
    override fun hi(a: I256): I128 = a.hi.toI128()
    override fun fromLoHi(lo: I128, hi: I128): I256 = I256(lo = lo.toU128(), hi = hi.toU128())
}

internal object U128Spec : HIntSpec<U128, I128, U128, U256> {
    override val signed: Boolean = false
    override val bits: UInt = 128u
    override val zero: U128 = U128.ZERO
    override val one: U128 = U128.ONE
    override val min: U128 = U128.MIN
    override val max: U128 = U128.MAX
    override val dSpec: DIntSpec<U256, U128> get() = U256DIntSpec

    override fun bitOr(a: U128, b: U128): U128 = a or b
    override fun bitNot(a: U128): U128 = a.inv()
    override fun shlU32(a: U128, n: UInt): U128 = a shl (n.toInt() and 127)
    override fun toSigned(a: U128): I128 = a.toI128()
    override fun toUnsigned(a: U128): U128 = a
    override fun fromUnsigned(u: U128): U128 = u
    override fun abs(a: U128): U128 = a
    override fun fromBool(b: Boolean): U128 = if (b) U128.ONE else U128.ZERO
    override fun fromU8(v: UByte): U128 = U128.fromUByte(v)
    override fun fromU16(v: UShort): U128 = U128.fromUShort(v)
    override fun fromU32(v: UInt): U128 = U128.fromUInt(v)
    override fun fromI32(v: Int): U128 = U128.fromInt(v)
    override fun toU32Lossy(a: U128): UInt = a.toUInt()
    override fun toI32Lossy(a: U128): Int = a.toInt()
    override fun toUsizeLossy(a: U128): Int = a.toInt()
    override fun eq(a: U128, b: U128): Boolean = a == b
    override fun cmp(a: U128, b: U128): Int = a.compareTo(b)
    override fun add(a: U128, b: U128): U128 = a + b
    override fun sub(a: U128, b: U128): U128 = a - b
    override fun mul(a: U128, b: U128): U128 = a * b
    override fun div(a: U128, b: U128): U128 = a / b
    override fun rem(a: U128, b: U128): U128 = a % b
    override fun bitAnd(a: U128, b: U128): U128 = a and b
    override fun bitXor(a: U128, b: U128): U128 = a xor b
    override fun shrU32(a: U128, n: UInt): U128 = a shr (n.toInt() and 127)
    override fun logicalShr(a: U128, other: UInt): U128 = wrappingShr(a, other)
    override fun absDiff(a: U128, other: U128): U128 = if (a >= other) a - other else other - a
    override fun checkedAdd(a: U128, other: U128): U128? {
        val r = a + other
        return if (r >= a) r else null
    }
    override fun checkedSub(a: U128, other: U128): U128? = if (a >= other) a - other else null
    override fun wrappingNeg(a: U128): U128 = U128.ZERO - a
    override fun wrappingAdd(a: U128, other: U128): U128 = a + other
    override fun wrappingMul(a: U128, other: U128): U128 = a * other
    override fun wrappingSub(a: U128, other: U128): U128 = a - other
    override fun wrappingShl(a: U128, other: UInt): U128 = a shl (other.toInt() and 127)
    override fun wrappingShr(a: U128, other: UInt): U128 = a shr (other.toInt() and 127)
    override fun rotateLeft(a: U128, other: UInt): U128 {
        val k = other.toInt() and 127
        return if (k == 0) a else (a shl k) or (a shr (128 - k))
    }
    override fun overflowingAdd(a: U128, other: U128): Pair<U128, Boolean> {
        val r = a + other
        return Pair(r, r < a)
    }
    override fun overflowingSub(a: U128, other: U128): Pair<U128, Boolean> = Pair(a - other, a < other)
    override fun leadingZeros(a: U128): UInt =
        if (a.high != 0uL) {
            a.high.countLeadingZeroBits().toUInt()
        } else {
            64u + a.low.countLeadingZeroBits().toUInt()
        }

    override fun widen(a: U128): U256 = U256(lo = a, hi = U128.ZERO)
    override fun zeroWiden(a: U128): U256 = widen(a)
    override fun widenHi(a: U128): U256 = U256(lo = U128.ZERO, hi = a)

    override fun zeroWidenMul(a: U128, rhs: U128): U256 {
        val l0 = a and U128_LO_MASK
        val l1 = rhs and U128_LO_MASK
        val h0 = a shr 64
        val h1 = rhs shr 64

        val pLl = l0 * l1
        val pLh = l0 * h1
        val pHl = h0 * l1
        val pHh = h0 * h1

        val s0 = pHl + (pLl shr 64)
        val s1 = (pLl and U128_LO_MASK) + (s0 shl 64)
        val s2 = pLh + (s1 shr 64)

        val lo = (pLl and U128_LO_MASK) + (s2 shl 64)
        val hi = pHh + (s0 shr 64) + (s2 shr 64)
        return U256(lo = lo, hi = hi)
    }

    override fun widenMul(a: U128, rhs: U128): U256 = zeroWidenMul(a, rhs)
}

internal object I128Spec : IntSpec<I128, I128, U128> {
    override val signed: Boolean = true
    override val bits: UInt = 128u
    override val zero: I128 = I128.ZERO
    override val one: I128 = I128.ONE
    override val min: I128 = I128.MIN
    override val max: I128 = I128.MAX

    override fun bitOr(a: I128, b: I128): I128 = a or b
    override fun bitNot(a: I128): I128 = a.inv()
    override fun shlU32(a: I128, n: UInt): I128 = a shl (n.toInt() and 127)
    override fun toSigned(a: I128): I128 = a
    override fun toUnsigned(a: I128): U128 = a.toU128()
    override fun fromUnsigned(u: U128): I128 = u.toI128()
    override fun abs(a: I128): I128 = if (a.high < 0L) -a else a
    override fun fromBool(b: Boolean): I128 = if (b) I128.ONE else I128.ZERO
    override fun fromU8(v: UByte): I128 = I128.fromUByte(v)
    override fun fromU16(v: UShort): I128 = I128.fromUShort(v)
    override fun fromU32(v: UInt): I128 = I128.fromUInt(v)
    override fun fromI32(v: Int): I128 = I128.fromInt(v)
    override fun toU32Lossy(a: I128): UInt = a.toUInt()
    override fun toI32Lossy(a: I128): Int = a.toInt()
    override fun toUsizeLossy(a: I128): Int = a.toInt()
    override fun eq(a: I128, b: I128): Boolean = a == b
    override fun cmp(a: I128, b: I128): Int = a.compareTo(b)
    override fun add(a: I128, b: I128): I128 = a + b
    override fun sub(a: I128, b: I128): I128 = a - b
    override fun mul(a: I128, b: I128): I128 = a * b
    override fun div(a: I128, b: I128): I128 = a / b
    override fun rem(a: I128, b: I128): I128 = a % b
    override fun bitAnd(a: I128, b: I128): I128 = a and b
    override fun bitXor(a: I128, b: I128): I128 = a xor b
    override fun shrU32(a: I128, n: UInt): I128 = a shr (n.toInt() and 127)
    override fun logicalShr(a: I128, other: UInt): I128 = (a.toU128() shr (other.toInt() and 127)).toI128()
    override fun absDiff(a: I128, other: I128): U128 =
        if (a >= other) (a - other).toU128() else (other - a).toU128()
    override fun checkedAdd(a: I128, other: I128): I128? {
        val r = a + other
        return if (((a.high xor r.high) and (other.high xor r.high)) >= 0L) r else null
    }
    override fun checkedSub(a: I128, other: I128): I128? {
        val r = a - other
        return if (((a.high xor other.high) and (a.high xor r.high)) >= 0L) r else null
    }
    override fun wrappingNeg(a: I128): I128 = -a
    override fun wrappingAdd(a: I128, other: I128): I128 = a + other
    override fun wrappingMul(a: I128, other: I128): I128 = a * other
    override fun wrappingSub(a: I128, other: I128): I128 = a - other
    override fun wrappingShl(a: I128, other: UInt): I128 = a shl (other.toInt() and 127)
    override fun wrappingShr(a: I128, other: UInt): I128 = a shr (other.toInt() and 127)
    override fun rotateLeft(a: I128, other: UInt): I128 = U128Spec.rotateLeft(a.toU128(), other).toI128()
    override fun overflowingAdd(a: I128, other: I128): Pair<I128, Boolean> {
        val r = a + other
        return Pair(r, ((a.high xor r.high) and (other.high xor r.high)) < 0L)
    }
    override fun overflowingSub(a: I128, other: I128): Pair<I128, Boolean> {
        val r = a - other
        return Pair(r, ((a.high xor other.high) and (a.high xor r.high)) < 0L)
    }
    override fun leadingZeros(a: I128): UInt = U128Spec.leadingZeros(a.toU128())

    internal fun widen(a: I128): I256 =
        if (a.high < 0L) {
            I256(lo = a.toU128(), hi = U128.MAX)
        } else {
            I256(lo = a.toU128(), hi = U128.ZERO)
        }

    internal fun zeroWiden(a: I128): I256 = I256(lo = a.toU128(), hi = U128.ZERO)

    internal fun widenHi(a: I128): I256 = widen(a) shl 128u

    internal fun zeroWidenMul(a: I128, rhs: I128): I256 =
        U128Spec.zeroWidenMul(a.toU128(), rhs.toU128()).signed()
}
