@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math

@Suppress("NOTHING_TO_INLINE")
internal inline fun forceEval(x: Float): Float = x

@Suppress("NOTHING_TO_INLINE")
internal inline fun forceEval(x: Double): Double = x

internal fun zeroF32(): Float = 0.0f

internal fun zeroF64(): Double = 0.0

@Suppress("NOTHING_TO_INLINE")
internal inline fun getHighWord(x: Double): UInt = (x.toRawBits().toULong() shr 32).toUInt()

@Suppress("NOTHING_TO_INLINE")
internal inline fun getLowWord(x: Double): UInt = x.toRawBits().toULong().toUInt()

@Suppress("NOTHING_TO_INLINE")
internal inline fun withSetHighWord(
    f: Double,
    hi: UInt,
): Double {
    var tmp = f.toRawBits().toULong()
    tmp = tmp and 0x00000000FFFFFFFFuL
    tmp = tmp or (hi.toULong() shl 32)
    return Double.fromBits(tmp.toLong())
}

@Suppress("NOTHING_TO_INLINE")
internal inline fun withSetLowWord(
    f: Double,
    lo: UInt,
): Double {
    var tmp = f.toRawBits().toULong()
    tmp = tmp and 0xFFFFFFFF00000000uL
    tmp = tmp or lo.toULong()
    return Double.fromBits(tmp.toLong())
}

@Suppress("NOTHING_TO_INLINE")
internal inline fun combineWords(
    hi: UInt,
    lo: UInt,
): Double = Double.fromBits(((hi.toULong() shl 32) or lo.toULong()).toLong())
