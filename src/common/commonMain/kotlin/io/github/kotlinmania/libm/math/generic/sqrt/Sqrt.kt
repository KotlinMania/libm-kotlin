// port-lint: source math/generic/sqrt.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.sqrt

import io.github.kotlinmania.libm.math.support.big.U256
import io.github.kotlinmania.libm.math.support.coldPath
import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.inttraits.HIntSpec
import io.github.kotlinmania.libm.math.support.inttraits.U16Spec
import io.github.kotlinmania.libm.math.support.inttraits.U32Spec
import io.github.kotlinmania.libm.math.support.inttraits.U64Spec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128

internal interface SqrtHelperSpec<F, OS, U, D, S1, S1OS, S1D, S2, S2OS, S2D> {
    val floatSpec: FloatSpec<F, OS, U, D>
    val set1Spec: HIntSpec<S1, S1OS, S1, S1D>
    val set2Spec: HIntSpec<S2, S2OS, S2, S2D>
    val set1Rounds: UInt
    val set2Rounds: UInt
    val finalRounds: UInt

    fun uToSet1(v: U): S1

    fun uToSet2(v: U): S2

    fun set1ToSet2(v: S1): S2

    fun set2ToU(v: S2): U
}

private object F16SqrtSpec : SqrtHelperSpec<F16, Short, UShort, UInt, UShort, Short, UInt, UShort, Short, UInt> {
    override val floatSpec: FloatSpec<F16, Short, UShort, UInt> = F16Spec
    override val set1Spec: HIntSpec<UShort, Short, UShort, UInt> = U16Spec
    override val set2Spec: HIntSpec<UShort, Short, UShort, UInt> = U16Spec
    override val set1Rounds: UInt = 0u
    override val set2Rounds: UInt = 0u
    override val finalRounds: UInt = 2u

    override fun uToSet1(v: UShort): UShort = v

    override fun uToSet2(v: UShort): UShort = v

    override fun set1ToSet2(v: UShort): UShort = v

    override fun set2ToU(v: UShort): UShort = v
}

private object F32SqrtSpec : SqrtHelperSpec<Float, Int, UInt, ULong, UInt, Int, ULong, UInt, Int, ULong> {
    override val floatSpec: FloatSpec<Float, Int, UInt, ULong> = F32Spec
    override val set1Spec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val set2Spec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val set1Rounds: UInt = 0u
    override val set2Rounds: UInt = 0u
    override val finalRounds: UInt = 3u

    override fun uToSet1(v: UInt): UInt = v

    override fun uToSet2(v: UInt): UInt = v

    override fun set1ToSet2(v: UInt): UInt = v

    override fun set2ToU(v: UInt): UInt = v
}

private object F64SqrtSpec : SqrtHelperSpec<Double, Long, ULong, U128, UInt, Int, ULong, UInt, Int, ULong> {
    override val floatSpec: FloatSpec<Double, Long, ULong, U128> = F64Spec
    override val set1Spec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val set2Spec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val set1Rounds: UInt = 0u
    override val set2Rounds: UInt = 2u
    override val finalRounds: UInt = 2u

    override fun uToSet1(v: ULong): UInt = v.toUInt()

    override fun uToSet2(v: ULong): UInt = v.toUInt()

    override fun set1ToSet2(v: UInt): UInt = v

    override fun set2ToU(v: UInt): ULong = v.toULong()
}

private object F128SqrtSpec : SqrtHelperSpec<F128, I128, U128, U256, UInt, Int, ULong, ULong, Long, U128> {
    override val floatSpec: FloatSpec<F128, I128, U128, U256> = F128Spec
    override val set1Spec: HIntSpec<UInt, Int, UInt, ULong> = U32Spec
    override val set2Spec: HIntSpec<ULong, Long, ULong, U128> = U64Spec
    override val set1Rounds: UInt = 1u
    override val set2Rounds: UInt = 2u
    override val finalRounds: UInt = 2u

    override fun uToSet1(v: U128): UInt = v.toUInt()

    override fun uToSet2(v: U128): ULong = v.toULong()

    override fun set1ToSet2(v: UInt): ULong = v.toULong()

    override fun set2ToU(v: ULong): U128 = U128.fromULong(v)
}

internal fun <F, OS, U, D, S1, S1OS, S1D, S2, S2OS, S2D> sqrt(
    x: F,
    helper: SqrtHelperSpec<F, OS, U, D, S1, S1OS, S1D, S2, S2OS, S2D>,
): F = sqrtRound(x, Round.Nearest, helper).value

internal fun <F, OS, U, D, S1, S1OS, S1D, S2, S2OS, S2D> sqrtRound(
    x: F,
    @Suppress("UNUSED_PARAMETER") round: Round,
    helper: SqrtHelperSpec<F, OS, U, D, S1, S1OS, S1D, S2, S2OS, S2D>,
): FpResult<F> {
    val spec = helper.floatSpec
    val iSpec = spec.intSpec
    val s1Spec = helper.set1Spec
    val s2Spec = helper.set2Spec
    val zero = iSpec.zero
    val one = iSpec.one

    var ix = spec.toBits(x)
    val noshift = spec.bits <= 32u
    var topShifted = 0u
    val specialCase: Boolean
    if (noshift) {
        val expLsb = iSpec.shlU32(one, spec.sigBits)
        specialCase = iSpec.cmp(iSpec.wrappingSub(ix, expLsb), iSpec.sub(spec.expMask, expLsb)) >= 0
    } else {
        topShifted = iSpec.toU32Lossy(iSpec.shrU32(ix, spec.sigBits))
        specialCase = (topShifted - 1u) >= (spec.expSat - 1u)
    }

    if (specialCase) {
        coldPath()
        if (iSpec.eq(iSpec.shlU32(ix, 1u), zero)) {
            return FpResult.ok(x)
        }
        if (iSpec.eq(ix, spec.expMask)) {
            return FpResult.ok(x)
        }
        if (iSpec.cmp(ix, spec.expMask) > 0) {
            return FpResult.new(spec.nan, Status.INVALID)
        }

        val scaled = spec.mul(x, spec.fromParts(false, spec.sigBits + spec.expBias, zero))
        ix = spec.toBits(scaled)
        if (noshift) {
            ix = iSpec.wrappingSub(ix, iSpec.fromU32(spec.sigBits shl spec.sigBits.toInt()))
        } else {
            topShifted = spec.ex(scaled) - spec.sigBits
        }
    }

    val mU2: U
    var expShifted = 0u
    var expNoShift = zero
    if (!noshift) {
        var e = topShifted
        var m = iSpec.shlU32(iSpec.bitOr(ix, spec.implicitBit), spec.expBits)
        val even = (e and 1u) != 0u
        if (even) {
            m = iSpec.shrU32(m, 1u)
        }
        e = (e + (spec.expSat shr 1)) shr 1
        mU2 = m
        expShifted = e
    } else {
        val even = !iSpec.eq(iSpec.bitAnd(ix, iSpec.shlU32(one, spec.sigBits)), zero)
        var eNoshift = iSpec.shrU32(ix, 1u)
        val addBias = iSpec.shrU32(iSpec.bitXor(spec.expMask, iSpec.shrU32(spec.signMask, 1u)), 1u)
        eNoshift = iSpec.add(eNoshift, addBias)
        eNoshift = iSpec.bitAnd(eNoshift, spec.expMask)
        val m1 = iSpec.bitOr(iSpec.shlU32(ix, spec.expBits), spec.signMask)
        val m0 = iSpec.bitAnd(iSpec.shlU32(ix, spec.expBits - 1u), iSpec.bitNot(spec.signMask))
        mU2 = if (even) m0 else m1
        expNoShift = eNoshift
    }

    val i = iSpec.toUsizeLossy(iSpec.shrU32(ix, spec.sigBits - 6u)) and 0x7F

    val r1U0Init = s1Spec.shlU32(s1Spec.fromU16(RSQRT_TAB[i]), s1Spec.bits - 16u)
    val s1U2Init = helper.uToSet1(iSpec.shrU32(mU2, spec.bits - s1Spec.bits))
    val (r1U0, _) = goldschmidt(r1U0Init, s1U2Init, helper.set1Rounds, false, s1Spec)

    val r2U0Init = s2Spec.shlU32(helper.set1ToSet2(r1U0), s2Spec.bits - s1Spec.bits)
    val s2U2Init = helper.uToSet2(iSpec.shrU32(mU2, spec.bits - s2Spec.bits))
    val (r2U0, _) = goldschmidt(r2U0Init, s2U2Init, helper.set2Rounds, false, s2Spec)

    val rU0Init = iSpec.shlU32(helper.set2ToU(r2U0), spec.bits - s2Spec.bits)
    val (_, sU2) = goldschmidt(rU0Init, mU2, helper.finalRounds, true, iSpec)

    var m = iSpec.shrU32(sU2, spec.expBits - 2u)
    val shift = 2u * spec.sigBits - (spec.bits - 2u)
    val d0 = iSpec.wrappingSub(iSpec.shlU32(mU2, shift), iSpec.wrappingMul(m, m))
    val d1 = iSpec.wrappingSub(m, d0)
    m = iSpec.add(m, iSpec.shrU32(d1, spec.bits - 1u))
    m = iSpec.bitAnd(m, spec.sigMask)

    m =
        if (!noshift) {
            iSpec.bitOr(m, iSpec.shlU32(iSpec.fromU32(expShifted), spec.sigBits))
        } else {
            iSpec.bitOr(m, expNoShift)
        }

    var y = spec.fromBits(m)

    if (spec.bits > 16u) {
        val d2 = iSpec.wrappingAdd(iSpec.wrappingAdd(d1, m), one)
        var tiny =
            if (iSpec.eq(d2, zero)) {
                coldPath()
                zero
            } else {
                spec.implicitBit
            }
        tiny = iSpec.bitOr(tiny, iSpec.bitAnd(iSpec.bitXor(d1, d2), spec.signMask))
        val t = spec.fromBits(tiny)
        y = spec.add(y, t)
    }

    return FpResult.ok(y)
}

private fun <I, OS, D> wmulh(
    a: I,
    b: I,
    iSpec: HIntSpec<I, OS, I, D>,
): I = iSpec.dSpec.hi(iSpec.widenMul(a, b))

private fun <I, OS, D> goldschmidt(
    rU0In: I,
    sU2In: I,
    count: UInt,
    finalSet: Boolean,
    iSpec: HIntSpec<I, OS, I, D>,
): Pair<I, I> {
    var rU0 = rU0In
    var sU2 = sU2In
    val threeU2 = iSpec.shlU32(iSpec.fromU8(3u), iSpec.bits - 2u)
    var uU0 = rU0

    var iter = 0u
    while (iter < count) {
        sU2 = wmulh(sU2, uU0, iSpec)
        if (iter > 0u && (!finalSet || iter + 1u < count)) {
            sU2 = iSpec.shlU32(sU2, 1u)
        }
        val dU2 = wmulh(sU2, rU0, iSpec)
        uU0 = iSpec.wrappingSub(threeU2, dU2)
        rU0 = iSpec.shlU32(wmulh(rU0, uU0, iSpec), 1u)
        iter += 1u
    }
    return Pair(rU0, sU2)
}

private val RSQRT_TAB: UShortArray =
    ushortArrayOf(
        0xb451u,
        0xb2f0u,
        0xb196u,
        0xb044u,
        0xaef9u,
        0xadb6u,
        0xac79u,
        0xab43u,
        0xaa14u,
        0xa8ebu,
        0xa7c8u,
        0xa6aau,
        0xa592u,
        0xa480u,
        0xa373u,
        0xa26bu,
        0xa168u,
        0xa06au,
        0x9f70u,
        0x9e7bu,
        0x9d8au,
        0x9c9du,
        0x9bb5u,
        0x9ad1u,
        0x99f0u,
        0x9913u,
        0x983au,
        0x9765u,
        0x9693u,
        0x95c4u,
        0x94f8u,
        0x9430u,
        0x936bu,
        0x92a9u,
        0x91eau,
        0x912eu,
        0x9075u,
        0x8fbeu,
        0x8f0au,
        0x8e59u,
        0x8daau,
        0x8cfeu,
        0x8c54u,
        0x8bacu,
        0x8b07u,
        0x8a64u,
        0x89c4u,
        0x8925u,
        0x8889u,
        0x87eeu,
        0x8756u,
        0x86c0u,
        0x862bu,
        0x8599u,
        0x8508u,
        0x8479u,
        0x83ecu,
        0x8361u,
        0x82d8u,
        0x8250u,
        0x81c9u,
        0x8145u,
        0x80c2u,
        0x8040u,
        0xff02u,
        0xfd0eu,
        0xfb25u,
        0xf947u,
        0xf773u,
        0xf5aau,
        0xf3eau,
        0xf234u,
        0xf087u,
        0xeee3u,
        0xed47u,
        0xebb3u,
        0xea27u,
        0xe8a3u,
        0xe727u,
        0xe5b2u,
        0xe443u,
        0xe2dcu,
        0xe17au,
        0xe020u,
        0xdecbu,
        0xdd7du,
        0xdc34u,
        0xdaf1u,
        0xd9b3u,
        0xd87bu,
        0xd748u,
        0xd61au,
        0xd4f1u,
        0xd3cdu,
        0xd2adu,
        0xd192u,
        0xd07bu,
        0xcf69u,
        0xce5bu,
        0xcd51u,
        0xcc4au,
        0xcb48u,
        0xca4au,
        0xc94fu,
        0xc858u,
        0xc764u,
        0xc674u,
        0xc587u,
        0xc49du,
        0xc3b7u,
        0xc2d4u,
        0xc1f4u,
        0xc116u,
        0xc03cu,
        0xbf65u,
        0xbe90u,
        0xbdbeu,
        0xbcefu,
        0xbc23u,
        0xbb59u,
        0xba91u,
        0xb9ccu,
        0xb90au,
        0xb84au,
        0xb78cu,
        0xb6d0u,
        0xb617u,
        0xb560u,
    )

internal fun sqrt(x: F16): F16 = sqrt(x, F16SqrtSpec)

internal fun sqrt(x: Float): Float = sqrt(x, F32SqrtSpec)

internal fun sqrt(x: Double): Double = sqrt(x, F64SqrtSpec)

internal fun sqrt(x: F128): F128 = sqrt(x, F128SqrtSpec)

internal fun sqrtRound(
    x: F16,
    round: Round,
): FpResult<F16> = sqrtRound(x, round, F16SqrtSpec)

internal fun sqrtRound(
    x: Float,
    round: Round,
): FpResult<Float> = sqrtRound(x, round, F32SqrtSpec)

internal fun sqrtRound(
    x: Double,
    round: Round,
): FpResult<Double> = sqrtRound(x, round, F64SqrtSpec)

internal fun sqrtRound(
    x: F128,
    round: Round,
): FpResult<F128> = sqrtRound(x, round, F128SqrtSpec)
