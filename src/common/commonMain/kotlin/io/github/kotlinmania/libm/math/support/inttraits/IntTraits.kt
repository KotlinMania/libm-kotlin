// port-lint: source math/support/int_traits.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.inttraits

import io.github.kotlinmania.rustlang.core.U128
import kotlin.experimental.inv

/**
 * Minimal integer specification needed on all integer types, including wide integers.
 */
internal interface MinIntSpec<I> {
    val signed: Boolean
    val bits: UInt
    val zero: I
    val one: I
    val min: I
    val max: I

    fun bitOr(
        a: I,
        b: I,
    ): I

    fun bitNot(a: I): I

    fun shlU32(
        a: I,
        n: UInt,
    ): I
}

/**
 * Integer operations specification corresponding to `libm::math::support::Int`.
 */
internal interface IntSpec<I, OS, U> : MinIntSpec<I> {
    fun toSigned(a: I): OS

    fun toUnsigned(a: I): U

    fun fromUnsigned(u: U): I

    fun abs(a: I): I

    fun fromBool(b: Boolean): I

    fun fromU8(v: UByte): I

    fun fromU16(v: UShort): I

    fun fromU32(v: UInt): I

    fun fromI32(v: Int): I

    fun toU32Lossy(a: I): UInt

    fun toI32Lossy(a: I): Int

    fun toUsizeLossy(a: I): Int

    fun eq(
        a: I,
        b: I,
    ): Boolean

    fun cmp(
        a: I,
        b: I,
    ): Int

    fun add(
        a: I,
        b: I,
    ): I

    fun sub(
        a: I,
        b: I,
    ): I

    fun mul(
        a: I,
        b: I,
    ): I

    fun div(
        a: I,
        b: I,
    ): I

    fun rem(
        a: I,
        b: I,
    ): I

    fun bitAnd(
        a: I,
        b: I,
    ): I

    fun bitXor(
        a: I,
        b: I,
    ): I

    fun shlI32(
        a: I,
        n: Int,
    ): I = shlU32(a, n.toUInt())

    fun shrU32(
        a: I,
        n: UInt,
    ): I

    fun shrI32(
        a: I,
        n: Int,
    ): I = shrU32(a, n.toUInt())

    fun logicalShr(
        a: I,
        other: UInt,
    ): I

    fun absDiff(
        a: I,
        other: I,
    ): U

    fun isZero(a: I): Boolean = eq(a, zero)

    fun checkedAdd(
        a: I,
        other: I,
    ): I?

    fun checkedSub(
        a: I,
        other: I,
    ): I?

    fun wrappingNeg(a: I): I

    fun wrappingAdd(
        a: I,
        other: I,
    ): I

    fun wrappingMul(
        a: I,
        other: I,
    ): I

    fun wrappingSub(
        a: I,
        other: I,
    ): I

    fun wrappingShl(
        a: I,
        other: UInt,
    ): I

    fun wrappingShr(
        a: I,
        other: UInt,
    ): I

    fun rotateLeft(
        a: I,
        other: UInt,
    ): I

    fun overflowingAdd(
        a: I,
        other: I,
    ): Pair<I, Boolean>

    fun overflowingSub(
        a: I,
        other: I,
    ): Pair<I, Boolean>

    fun leadingZeros(a: I): UInt

    fun ilog2(a: I): UInt = bits - 1u - leadingZeros(a)
}

/**
 * Trait for integers twice the bit width of another integer.
 */
internal interface DIntSpec<D, H> : MinIntSpec<D> {
    fun lo(a: D): H

    fun hi(a: D): H

    fun loHi(a: D): Pair<H, H> = Pair(lo(a), hi(a))

    fun fromLoHi(
        lo: H,
        hi: H,
    ): D
}

/**
 * Trait for integers half the bit width of another integer.
 */
internal interface HIntSpec<H, OS, U, D> : IntSpec<H, OS, U> {
    val dSpec: DIntSpec<D, H>

    fun widen(a: H): D

    fun zeroWiden(a: H): D

    fun widenHi(a: H): D

    fun zeroWidenMul(
        a: H,
        rhs: H,
    ): D

    fun widenMul(
        a: H,
        rhs: H,
    ): D
}

internal object U8Spec : HIntSpec<UByte, Byte, UByte, UShort> {
    override val signed: Boolean = false
    override val bits: UInt = 8u
    override val zero: UByte = 0u
    override val one: UByte = 1u
    override val min: UByte = UByte.MIN_VALUE
    override val max: UByte = UByte.MAX_VALUE
    override val dSpec: DIntSpec<UShort, UByte> get() = U16DIntSpec

    override fun bitOr(a: UByte, b: UByte): UByte = a or b
    override fun bitNot(a: UByte): UByte = a.inv()
    override fun shlU32(a: UByte, n: UInt): UByte = ((a.toUInt() shl (n.toInt() and 7)) and 0xFFu).toUByte()
    override fun toSigned(a: UByte): Byte = a.toByte()
    override fun toUnsigned(a: UByte): UByte = a
    override fun fromUnsigned(u: UByte): UByte = u
    override fun abs(a: UByte): UByte = a
    override fun fromBool(b: Boolean): UByte = if (b) 1u else 0u
    override fun fromU8(v: UByte): UByte = v
    override fun fromU16(v: UShort): UByte = v.toUByte()
    override fun fromU32(v: UInt): UByte = v.toUByte()
    override fun fromI32(v: Int): UByte = v.toUByte()
    override fun toU32Lossy(a: UByte): UInt = a.toUInt()
    override fun toI32Lossy(a: UByte): Int = a.toInt()
    override fun toUsizeLossy(a: UByte): Int = a.toInt()
    override fun eq(a: UByte, b: UByte): Boolean = a == b
    override fun cmp(a: UByte, b: UByte): Int = a.compareTo(b)
    override fun add(a: UByte, b: UByte): UByte = wrappingAdd(a, b)
    override fun sub(a: UByte, b: UByte): UByte = wrappingSub(a, b)
    override fun mul(a: UByte, b: UByte): UByte = wrappingMul(a, b)
    override fun div(a: UByte, b: UByte): UByte = (a / b).toUByte()
    override fun rem(a: UByte, b: UByte): UByte = (a % b).toUByte()
    override fun bitAnd(a: UByte, b: UByte): UByte = a and b
    override fun bitXor(a: UByte, b: UByte): UByte = a xor b
    override fun shrU32(a: UByte, n: UInt): UByte = (a.toUInt() shr (n.toInt() and 7)).toUByte()
    override fun logicalShr(a: UByte, other: UInt): UByte = wrappingShr(a, other)
    override fun absDiff(a: UByte, other: UByte): UByte = if (a >= other) (a - other).toUByte() else (other - a).toUByte()
    override fun checkedAdd(a: UByte, other: UByte): UByte? {
        val s = a.toUInt() + other.toUInt()
        return if (s <= 0xFFu) s.toUByte() else null
    }
    override fun checkedSub(a: UByte, other: UByte): UByte? = if (a >= other) (a - other).toUByte() else null
    override fun wrappingNeg(a: UByte): UByte = (0u - a.toUInt()).toUByte()
    override fun wrappingAdd(a: UByte, other: UByte): UByte = (a.toUInt() + other.toUInt()).toUByte()
    override fun wrappingMul(a: UByte, other: UByte): UByte = (a.toUInt() * other.toUInt()).toUByte()
    override fun wrappingSub(a: UByte, other: UByte): UByte = (a.toUInt() - other.toUInt()).toUByte()
    override fun wrappingShl(a: UByte, other: UInt): UByte = shlU32(a, other)
    override fun wrappingShr(a: UByte, other: UInt): UByte = shrU32(a, other)
    override fun rotateLeft(a: UByte, other: UInt): UByte {
        val k = other.toInt() and 7
        val v = a.toInt() and 0xFF
        return (((v shl k) or (v ushr (8 - k))) and 0xFF).toUByte()
    }
    override fun overflowingAdd(a: UByte, other: UByte): Pair<UByte, Boolean> {
        val s = a.toUInt() + other.toUInt()
        return Pair(s.toUByte(), s > 0xFFu)
    }
    override fun overflowingSub(a: UByte, other: UByte): Pair<UByte, Boolean> =
        Pair((a.toUInt() - other.toUInt()).toUByte(), a < other)
    override fun leadingZeros(a: UByte): UInt = a.countLeadingZeroBits().toUInt()
    override fun widen(a: UByte): UShort = a.toUShort()
    override fun zeroWiden(a: UByte): UShort = a.toUShort()
    override fun widenHi(a: UByte): UShort = (a.toUInt() shl 8).toUShort()
    override fun zeroWidenMul(a: UByte, rhs: UByte): UShort = (a.toUInt() * rhs.toUInt()).toUShort()
    override fun widenMul(a: UByte, rhs: UByte): UShort = zeroWidenMul(a, rhs)
}

internal object U16DIntSpec : DIntSpec<UShort, UByte> {
    override val signed: Boolean = false
    override val bits: UInt = 16u
    override val zero: UShort = 0u
    override val one: UShort = 1u
    override val min: UShort = UShort.MIN_VALUE
    override val max: UShort = UShort.MAX_VALUE
    override fun bitOr(a: UShort, b: UShort): UShort = a or b
    override fun bitNot(a: UShort): UShort = a.inv()
    override fun shlU32(a: UShort, n: UInt): UShort = ((a.toUInt() shl (n.toInt() and 15)) and 0xFFFFu).toUShort()
    override fun lo(a: UShort): UByte = a.toUByte()
    override fun hi(a: UShort): UByte = (a.toUInt() shr 8).toUByte()
    override fun fromLoHi(lo: UByte, hi: UByte): UShort = (lo.toUInt() or (hi.toUInt() shl 8)).toUShort()
}

internal object U16Spec : HIntSpec<UShort, Short, UShort, UInt> {
    override val signed: Boolean = false
    override val bits: UInt = 16u
    override val zero: UShort = 0u
    override val one: UShort = 1u
    override val min: UShort = UShort.MIN_VALUE
    override val max: UShort = UShort.MAX_VALUE
    override val dSpec: DIntSpec<UInt, UShort> get() = U32DIntSpec

    override fun bitOr(a: UShort, b: UShort): UShort = a or b
    override fun bitNot(a: UShort): UShort = a.inv()
    override fun shlU32(a: UShort, n: UInt): UShort = ((a.toUInt() shl (n.toInt() and 15)) and 0xFFFFu).toUShort()
    override fun toSigned(a: UShort): Short = a.toShort()
    override fun toUnsigned(a: UShort): UShort = a
    override fun fromUnsigned(u: UShort): UShort = u
    override fun abs(a: UShort): UShort = a
    override fun fromBool(b: Boolean): UShort = if (b) 1u else 0u
    override fun fromU8(v: UByte): UShort = v.toUShort()
    override fun fromU16(v: UShort): UShort = v
    override fun fromU32(v: UInt): UShort = v.toUShort()
    override fun fromI32(v: Int): UShort = v.toUShort()
    override fun toU32Lossy(a: UShort): UInt = a.toUInt()
    override fun toI32Lossy(a: UShort): Int = a.toInt()
    override fun toUsizeLossy(a: UShort): Int = a.toInt()
    override fun eq(a: UShort, b: UShort): Boolean = a == b
    override fun cmp(a: UShort, b: UShort): Int = a.compareTo(b)
    override fun add(a: UShort, b: UShort): UShort = wrappingAdd(a, b)
    override fun sub(a: UShort, b: UShort): UShort = wrappingSub(a, b)
    override fun mul(a: UShort, b: UShort): UShort = wrappingMul(a, b)
    override fun div(a: UShort, b: UShort): UShort = (a / b).toUShort()
    override fun rem(a: UShort, b: UShort): UShort = (a % b).toUShort()
    override fun bitAnd(a: UShort, b: UShort): UShort = a and b
    override fun bitXor(a: UShort, b: UShort): UShort = a xor b
    override fun shrU32(a: UShort, n: UInt): UShort = (a.toUInt() shr (n.toInt() and 15)).toUShort()
    override fun logicalShr(a: UShort, other: UInt): UShort = wrappingShr(a, other)
    override fun absDiff(a: UShort, other: UShort): UShort =
        if (a >= other) (a - other).toUShort() else (other - a).toUShort()
    override fun checkedAdd(a: UShort, other: UShort): UShort? {
        val s = a.toUInt() + other.toUInt()
        return if (s <= 0xFFFFu) s.toUShort() else null
    }
    override fun checkedSub(a: UShort, other: UShort): UShort? = if (a >= other) (a - other).toUShort() else null
    override fun wrappingNeg(a: UShort): UShort = (0u - a.toUInt()).toUShort()
    override fun wrappingAdd(a: UShort, other: UShort): UShort = (a.toUInt() + other.toUInt()).toUShort()
    override fun wrappingMul(a: UShort, other: UShort): UShort = (a.toUInt() * other.toUInt()).toUShort()
    override fun wrappingSub(a: UShort, other: UShort): UShort = (a.toUInt() - other.toUInt()).toUShort()
    override fun wrappingShl(a: UShort, other: UInt): UShort = shlU32(a, other)
    override fun wrappingShr(a: UShort, other: UInt): UShort = shrU32(a, other)
    override fun rotateLeft(a: UShort, other: UInt): UShort = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: UShort, other: UShort): Pair<UShort, Boolean> {
        val s = a.toUInt() + other.toUInt()
        return Pair(s.toUShort(), s > 0xFFFFu)
    }
    override fun overflowingSub(a: UShort, other: UShort): Pair<UShort, Boolean> =
        Pair((a.toUInt() - other.toUInt()).toUShort(), a < other)
    override fun leadingZeros(a: UShort): UInt = a.countLeadingZeroBits().toUInt()
    override fun widen(a: UShort): UInt = a.toUInt()
    override fun zeroWiden(a: UShort): UInt = a.toUInt()
    override fun widenHi(a: UShort): UInt = a.toUInt() shl 16
    override fun zeroWidenMul(a: UShort, rhs: UShort): UInt = a.toUInt() * rhs.toUInt()
    override fun widenMul(a: UShort, rhs: UShort): UInt = zeroWidenMul(a, rhs)
}

internal object I16Spec : IntSpec<Short, Short, UShort> {
    override val signed: Boolean = true
    override val bits: UInt = 16u
    override val zero: Short = 0
    override val one: Short = 1
    override val min: Short = Short.MIN_VALUE
    override val max: Short = Short.MAX_VALUE

    override fun bitOr(a: Short, b: Short): Short = (a.toInt() or b.toInt()).toShort()
    override fun bitNot(a: Short): Short = a.inv()
    override fun shlU32(a: Short, n: UInt): Short = (a.toInt() shl (n.toInt() and 15)).toShort()
    override fun toSigned(a: Short): Short = a
    override fun toUnsigned(a: Short): UShort = a.toUShort()
    override fun fromUnsigned(u: UShort): Short = u.toShort()
    override fun abs(a: Short): Short = if (a < 0) (-a.toInt()).toShort() else a
    override fun fromBool(b: Boolean): Short = if (b) 1 else 0
    override fun fromU8(v: UByte): Short = v.toShort()
    override fun fromU16(v: UShort): Short = v.toShort()
    override fun fromU32(v: UInt): Short = v.toShort()
    override fun fromI32(v: Int): Short = v.toShort()
    override fun toU32Lossy(a: Short): UInt = a.toUInt()
    override fun toI32Lossy(a: Short): Int = a.toInt()
    override fun toUsizeLossy(a: Short): Int = a.toInt()
    override fun eq(a: Short, b: Short): Boolean = a == b
    override fun cmp(a: Short, b: Short): Int = a.compareTo(b)
    override fun add(a: Short, b: Short): Short = wrappingAdd(a, b)
    override fun sub(a: Short, b: Short): Short = wrappingSub(a, b)
    override fun mul(a: Short, b: Short): Short = wrappingMul(a, b)
    override fun div(a: Short, b: Short): Short = (a / b).toShort()
    override fun rem(a: Short, b: Short): Short = (a % b).toShort()
    override fun bitAnd(a: Short, b: Short): Short = (a.toInt() and b.toInt()).toShort()
    override fun bitXor(a: Short, b: Short): Short = (a.toInt() xor b.toInt()).toShort()
    override fun shrU32(a: Short, n: UInt): Short = (a.toInt() shr (n.toInt() and 15)).toShort()
    override fun logicalShr(a: Short, other: UInt): Short = U16Spec.wrappingShr(a.toUShort(), other).toShort()
    override fun absDiff(a: Short, other: Short): UShort =
        (if (a >= other) a.toInt() - other.toInt() else other.toInt() - a.toInt()).toUShort()
    override fun checkedAdd(a: Short, other: Short): Short? {
        val s = a.toInt() + other.toInt()
        return if (s in Short.MIN_VALUE..Short.MAX_VALUE) s.toShort() else null
    }
    override fun checkedSub(a: Short, other: Short): Short? {
        val s = a.toInt() - other.toInt()
        return if (s in Short.MIN_VALUE..Short.MAX_VALUE) s.toShort() else null
    }
    override fun wrappingNeg(a: Short): Short = (-a.toInt()).toShort()
    override fun wrappingAdd(a: Short, other: Short): Short = (a.toInt() + other.toInt()).toShort()
    override fun wrappingMul(a: Short, other: Short): Short = (a.toInt() * other.toInt()).toShort()
    override fun wrappingSub(a: Short, other: Short): Short = (a.toInt() - other.toInt()).toShort()
    override fun wrappingShl(a: Short, other: UInt): Short = shlU32(a, other)
    override fun wrappingShr(a: Short, other: UInt): Short = shrU32(a, other)
    override fun rotateLeft(a: Short, other: UInt): Short = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: Short, other: Short): Pair<Short, Boolean> {
        val s = a.toInt() + other.toInt()
        return Pair(s.toShort(), s !in Short.MIN_VALUE..Short.MAX_VALUE)
    }
    override fun overflowingSub(a: Short, other: Short): Pair<Short, Boolean> {
        val s = a.toInt() - other.toInt()
        return Pair(s.toShort(), s !in Short.MIN_VALUE..Short.MAX_VALUE)
    }
    override fun leadingZeros(a: Short): UInt = a.countLeadingZeroBits().toUInt()
}

internal object U32DIntSpec : DIntSpec<UInt, UShort> {
    override val signed: Boolean = false
    override val bits: UInt = 32u
    override val zero: UInt = 0u
    override val one: UInt = 1u
    override val min: UInt = UInt.MIN_VALUE
    override val max: UInt = UInt.MAX_VALUE
    override fun bitOr(a: UInt, b: UInt): UInt = a or b
    override fun bitNot(a: UInt): UInt = a.inv()
    override fun shlU32(a: UInt, n: UInt): UInt = a shl (n.toInt() and 31)
    override fun lo(a: UInt): UShort = a.toUShort()
    override fun hi(a: UInt): UShort = (a shr 16).toUShort()
    override fun fromLoHi(lo: UShort, hi: UShort): UInt = lo.toUInt() or (hi.toUInt() shl 16)
}

internal object U32Spec : HIntSpec<UInt, Int, UInt, ULong> {
    override val signed: Boolean = false
    override val bits: UInt = 32u
    override val zero: UInt = 0u
    override val one: UInt = 1u
    override val min: UInt = UInt.MIN_VALUE
    override val max: UInt = UInt.MAX_VALUE
    override val dSpec: DIntSpec<ULong, UInt> get() = U64DIntSpec

    override fun bitOr(a: UInt, b: UInt): UInt = a or b
    override fun bitNot(a: UInt): UInt = a.inv()
    override fun shlU32(a: UInt, n: UInt): UInt = a shl (n.toInt() and 31)
    override fun toSigned(a: UInt): Int = a.toInt()
    override fun toUnsigned(a: UInt): UInt = a
    override fun fromUnsigned(u: UInt): UInt = u
    override fun abs(a: UInt): UInt = a
    override fun fromBool(b: Boolean): UInt = if (b) 1u else 0u
    override fun fromU8(v: UByte): UInt = v.toUInt()
    override fun fromU16(v: UShort): UInt = v.toUInt()
    override fun fromU32(v: UInt): UInt = v
    override fun fromI32(v: Int): UInt = v.toUInt()
    override fun toU32Lossy(a: UInt): UInt = a
    override fun toI32Lossy(a: UInt): Int = a.toInt()
    override fun toUsizeLossy(a: UInt): Int = a.toInt()
    override fun eq(a: UInt, b: UInt): Boolean = a == b
    override fun cmp(a: UInt, b: UInt): Int = a.compareTo(b)
    override fun add(a: UInt, b: UInt): UInt = a + b
    override fun sub(a: UInt, b: UInt): UInt = a - b
    override fun mul(a: UInt, b: UInt): UInt = a * b
    override fun div(a: UInt, b: UInt): UInt = a / b
    override fun rem(a: UInt, b: UInt): UInt = a % b
    override fun bitAnd(a: UInt, b: UInt): UInt = a and b
    override fun bitXor(a: UInt, b: UInt): UInt = a xor b
    override fun shrU32(a: UInt, n: UInt): UInt = a shr (n.toInt() and 31)
    override fun logicalShr(a: UInt, other: UInt): UInt = wrappingShr(a, other)
    override fun absDiff(a: UInt, other: UInt): UInt = if (a >= other) a - other else other - a
    override fun checkedAdd(a: UInt, other: UInt): UInt? {
        val r = a + other
        return if (r >= a) r else null
    }
    override fun checkedSub(a: UInt, other: UInt): UInt? = if (a >= other) a - other else null
    override fun wrappingNeg(a: UInt): UInt = 0u - a
    override fun wrappingAdd(a: UInt, other: UInt): UInt = a + other
    override fun wrappingMul(a: UInt, other: UInt): UInt = a * other
    override fun wrappingSub(a: UInt, other: UInt): UInt = a - other
    override fun wrappingShl(a: UInt, other: UInt): UInt = a shl (other.toInt() and 31)
    override fun wrappingShr(a: UInt, other: UInt): UInt = a shr (other.toInt() and 31)
    override fun rotateLeft(a: UInt, other: UInt): UInt = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: UInt, other: UInt): Pair<UInt, Boolean> {
        val r = a + other
        return Pair(r, r < a)
    }
    override fun overflowingSub(a: UInt, other: UInt): Pair<UInt, Boolean> = Pair(a - other, a < other)
    override fun leadingZeros(a: UInt): UInt = a.countLeadingZeroBits().toUInt()
    override fun widen(a: UInt): ULong = a.toULong()
    override fun zeroWiden(a: UInt): ULong = a.toULong()
    override fun widenHi(a: UInt): ULong = a.toULong() shl 32
    override fun zeroWidenMul(a: UInt, rhs: UInt): ULong = a.toULong() * rhs.toULong()
    override fun widenMul(a: UInt, rhs: UInt): ULong = zeroWidenMul(a, rhs)
}

internal object I32Spec : IntSpec<Int, Int, UInt> {
    override val signed: Boolean = true
    override val bits: UInt = 32u
    override val zero: Int = 0
    override val one: Int = 1
    override val min: Int = Int.MIN_VALUE
    override val max: Int = Int.MAX_VALUE

    override fun bitOr(a: Int, b: Int): Int = a or b
    override fun bitNot(a: Int): Int = a.inv()
    override fun shlU32(a: Int, n: UInt): Int = a shl (n.toInt() and 31)
    override fun toSigned(a: Int): Int = a
    override fun toUnsigned(a: Int): UInt = a.toUInt()
    override fun fromUnsigned(u: UInt): Int = u.toInt()
    override fun abs(a: Int): Int = kotlin.math.abs(a)
    override fun fromBool(b: Boolean): Int = if (b) 1 else 0
    override fun fromU8(v: UByte): Int = v.toInt()
    override fun fromU16(v: UShort): Int = v.toInt()
    override fun fromU32(v: UInt): Int = v.toInt()
    override fun fromI32(v: Int): Int = v
    override fun toU32Lossy(a: Int): UInt = a.toUInt()
    override fun toI32Lossy(a: Int): Int = a
    override fun toUsizeLossy(a: Int): Int = a
    override fun eq(a: Int, b: Int): Boolean = a == b
    override fun cmp(a: Int, b: Int): Int = a.compareTo(b)
    override fun add(a: Int, b: Int): Int = a + b
    override fun sub(a: Int, b: Int): Int = a - b
    override fun mul(a: Int, b: Int): Int = a * b
    override fun div(a: Int, b: Int): Int = a / b
    override fun rem(a: Int, b: Int): Int = a % b
    override fun bitAnd(a: Int, b: Int): Int = a and b
    override fun bitXor(a: Int, b: Int): Int = a xor b
    override fun shrU32(a: Int, n: UInt): Int = a shr (n.toInt() and 31)
    override fun logicalShr(a: Int, other: UInt): Int = (a ushr (other.toInt() and 31))
    override fun absDiff(a: Int, other: Int): UInt =
        (if (a >= other) a.toLong() - other.toLong() else other.toLong() - a.toLong()).toUInt()
    override fun checkedAdd(a: Int, other: Int): Int? {
        val s = a.toLong() + other.toLong()
        return if (s in Int.MIN_VALUE..Int.MAX_VALUE) s.toInt() else null
    }
    override fun checkedSub(a: Int, other: Int): Int? {
        val s = a.toLong() - other.toLong()
        return if (s in Int.MIN_VALUE..Int.MAX_VALUE) s.toInt() else null
    }
    override fun wrappingNeg(a: Int): Int = 0 - a
    override fun wrappingAdd(a: Int, other: Int): Int = a + other
    override fun wrappingMul(a: Int, other: Int): Int = a * other
    override fun wrappingSub(a: Int, other: Int): Int = a - other
    override fun wrappingShl(a: Int, other: UInt): Int = a shl (other.toInt() and 31)
    override fun wrappingShr(a: Int, other: UInt): Int = a shr (other.toInt() and 31)
    override fun rotateLeft(a: Int, other: UInt): Int = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: Int, other: Int): Pair<Int, Boolean> {
        val s = a.toLong() + other.toLong()
        return Pair(s.toInt(), s !in Int.MIN_VALUE..Int.MAX_VALUE)
    }
    override fun overflowingSub(a: Int, other: Int): Pair<Int, Boolean> {
        val s = a.toLong() - other.toLong()
        return Pair(s.toInt(), s !in Int.MIN_VALUE..Int.MAX_VALUE)
    }
    override fun leadingZeros(a: Int): UInt = a.countLeadingZeroBits().toUInt()
}

internal object U64DIntSpec : DIntSpec<ULong, UInt> {
    override val signed: Boolean = false
    override val bits: UInt = 64u
    override val zero: ULong = 0uL
    override val one: ULong = 1uL
    override val min: ULong = ULong.MIN_VALUE
    override val max: ULong = ULong.MAX_VALUE
    override fun bitOr(a: ULong, b: ULong): ULong = a or b
    override fun bitNot(a: ULong): ULong = a.inv()
    override fun shlU32(a: ULong, n: UInt): ULong = a shl (n.toInt() and 63)
    override fun lo(a: ULong): UInt = a.toUInt()
    override fun hi(a: ULong): UInt = (a shr 32).toUInt()
    override fun fromLoHi(lo: UInt, hi: UInt): ULong = lo.toULong() or (hi.toULong() shl 32)
}

internal object U64Spec : HIntSpec<ULong, Long, ULong, U128> {
    override val signed: Boolean = false
    override val bits: UInt = 64u
    override val zero: ULong = 0uL
    override val one: ULong = 1uL
    override val min: ULong = ULong.MIN_VALUE
    override val max: ULong = ULong.MAX_VALUE
    override val dSpec: DIntSpec<U128, ULong> get() = U128DIntSpec

    override fun bitOr(a: ULong, b: ULong): ULong = a or b
    override fun bitNot(a: ULong): ULong = a.inv()
    override fun shlU32(a: ULong, n: UInt): ULong = a shl (n.toInt() and 63)
    override fun toSigned(a: ULong): Long = a.toLong()
    override fun toUnsigned(a: ULong): ULong = a
    override fun fromUnsigned(u: ULong): ULong = u
    override fun abs(a: ULong): ULong = a
    override fun fromBool(b: Boolean): ULong = if (b) 1uL else 0uL
    override fun fromU8(v: UByte): ULong = v.toULong()
    override fun fromU16(v: UShort): ULong = v.toULong()
    override fun fromU32(v: UInt): ULong = v.toULong()
    override fun fromI32(v: Int): ULong = v.toLong().toULong()
    override fun toU32Lossy(a: ULong): UInt = a.toUInt()
    override fun toI32Lossy(a: ULong): Int = a.toInt()
    override fun toUsizeLossy(a: ULong): Int = a.toInt()
    override fun eq(a: ULong, b: ULong): Boolean = a == b
    override fun cmp(a: ULong, b: ULong): Int = a.compareTo(b)
    override fun add(a: ULong, b: ULong): ULong = a + b
    override fun sub(a: ULong, b: ULong): ULong = a - b
    override fun mul(a: ULong, b: ULong): ULong = a * b
    override fun div(a: ULong, b: ULong): ULong = a / b
    override fun rem(a: ULong, b: ULong): ULong = a % b
    override fun bitAnd(a: ULong, b: ULong): ULong = a and b
    override fun bitXor(a: ULong, b: ULong): ULong = a xor b
    override fun shrU32(a: ULong, n: UInt): ULong = a shr (n.toInt() and 63)
    override fun logicalShr(a: ULong, other: UInt): ULong = wrappingShr(a, other)
    override fun absDiff(a: ULong, other: ULong): ULong = if (a >= other) a - other else other - a
    override fun checkedAdd(a: ULong, other: ULong): ULong? {
        val r = a + other
        return if (r >= a) r else null
    }
    override fun checkedSub(a: ULong, other: ULong): ULong? = if (a >= other) a - other else null
    override fun wrappingNeg(a: ULong): ULong = 0uL - a
    override fun wrappingAdd(a: ULong, other: ULong): ULong = a + other
    override fun wrappingMul(a: ULong, other: ULong): ULong = a * other
    override fun wrappingSub(a: ULong, other: ULong): ULong = a - other
    override fun wrappingShl(a: ULong, other: UInt): ULong = a shl (other.toInt() and 63)
    override fun wrappingShr(a: ULong, other: UInt): ULong = a shr (other.toInt() and 63)
    override fun rotateLeft(a: ULong, other: UInt): ULong = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: ULong, other: ULong): Pair<ULong, Boolean> {
        val r = a + other
        return Pair(r, r < a)
    }
    override fun overflowingSub(a: ULong, other: ULong): Pair<ULong, Boolean> = Pair(a - other, a < other)
    override fun leadingZeros(a: ULong): UInt = a.countLeadingZeroBits().toUInt()
    override fun widen(a: ULong): U128 = U128(0uL, a)
    override fun zeroWiden(a: ULong): U128 = U128(0uL, a)
    override fun widenHi(a: ULong): U128 = U128(a, 0uL)
    override fun zeroWidenMul(a: ULong, rhs: ULong): U128 = U128(U128.mulHigh64(a, rhs), a * rhs)
    override fun widenMul(a: ULong, rhs: ULong): U128 = zeroWidenMul(a, rhs)
}

internal object I64Spec : IntSpec<Long, Long, ULong> {
    override val signed: Boolean = true
    override val bits: UInt = 64u
    override val zero: Long = 0L
    override val one: Long = 1L
    override val min: Long = Long.MIN_VALUE
    override val max: Long = Long.MAX_VALUE

    override fun bitOr(a: Long, b: Long): Long = a or b
    override fun bitNot(a: Long): Long = a.inv()
    override fun shlU32(a: Long, n: UInt): Long = a shl (n.toInt() and 63)
    override fun toSigned(a: Long): Long = a
    override fun toUnsigned(a: Long): ULong = a.toULong()
    override fun fromUnsigned(u: ULong): Long = u.toLong()
    override fun abs(a: Long): Long = kotlin.math.abs(a)
    override fun fromBool(b: Boolean): Long = if (b) 1L else 0L
    override fun fromU8(v: UByte): Long = v.toLong()
    override fun fromU16(v: UShort): Long = v.toLong()
    override fun fromU32(v: UInt): Long = v.toLong()
    override fun fromI32(v: Int): Long = v.toLong()
    override fun toU32Lossy(a: Long): UInt = a.toUInt()
    override fun toI32Lossy(a: Long): Int = a.toInt()
    override fun toUsizeLossy(a: Long): Int = a.toInt()
    override fun eq(a: Long, b: Long): Boolean = a == b
    override fun cmp(a: Long, b: Long): Int = a.compareTo(b)
    override fun add(a: Long, b: Long): Long = a + b
    override fun sub(a: Long, b: Long): Long = a - b
    override fun mul(a: Long, b: Long): Long = a * b
    override fun div(a: Long, b: Long): Long = a / b
    override fun rem(a: Long, b: Long): Long = a % b
    override fun bitAnd(a: Long, b: Long): Long = a and b
    override fun bitXor(a: Long, b: Long): Long = a xor b
    override fun shrU32(a: Long, n: UInt): Long = a shr (n.toInt() and 63)
    override fun logicalShr(a: Long, other: UInt): Long = (a ushr (other.toInt() and 63))
    override fun absDiff(a: Long, other: Long): ULong =
        if (a >= other) a.toULong() - other.toULong() else other.toULong() - a.toULong()
    override fun checkedAdd(a: Long, other: Long): Long? {
        val r = a + other
        return if (((a xor r) and (other xor r)) >= 0L) r else null
    }
    override fun checkedSub(a: Long, other: Long): Long? {
        val r = a - other
        return if (((a xor other) and (a xor r)) >= 0L) r else null
    }
    override fun wrappingNeg(a: Long): Long = 0L - a
    override fun wrappingAdd(a: Long, other: Long): Long = a + other
    override fun wrappingMul(a: Long, other: Long): Long = a * other
    override fun wrappingSub(a: Long, other: Long): Long = a - other
    override fun wrappingShl(a: Long, other: UInt): Long = a shl (other.toInt() and 63)
    override fun wrappingShr(a: Long, other: UInt): Long = a shr (other.toInt() and 63)
    override fun rotateLeft(a: Long, other: UInt): Long = a.rotateLeft(other.toInt())
    override fun overflowingAdd(a: Long, other: Long): Pair<Long, Boolean> {
        val r = a + other
        return Pair(r, ((a xor r) and (other xor r)) < 0L)
    }
    override fun overflowingSub(a: Long, other: Long): Pair<Long, Boolean> {
        val r = a - other
        return Pair(r, ((a xor other) and (a xor r)) < 0L)
    }
    override fun leadingZeros(a: Long): UInt = a.countLeadingZeroBits().toUInt()
}

internal object U128DIntSpec : DIntSpec<U128, ULong> {
    override val signed: Boolean = false
    override val bits: UInt = 128u
    override val zero: U128 = U128.ZERO
    override val one: U128 = U128.ONE
    override val min: U128 = U128.MIN
    override val max: U128 = U128.MAX
    override fun bitOr(a: U128, b: U128): U128 = a or b
    override fun bitNot(a: U128): U128 = a.inv()
    override fun shlU32(a: U128, n: UInt): U128 = a shl (n.toInt() and 127)
    override fun lo(a: U128): ULong = a.low
    override fun hi(a: U128): ULong = a.high
    override fun fromLoHi(lo: ULong, hi: ULong): U128 = U128(hi, lo)
}
