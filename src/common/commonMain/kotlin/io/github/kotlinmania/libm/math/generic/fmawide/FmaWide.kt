// port-lint: source math/generic/fma_wide.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmawide

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.HFloatSpec
import io.github.kotlinmania.rustlang.core.F16

/**
 * FMA implementation when a wider float precision is available.
 */
internal fun <F, FOS, FU, FD, B, BOS, BU, BD> fmaWideRound(
    x: F,
    y: F,
    z: F,
    round: Round,
    fSpec: HFloatSpec<F, FOS, FU, FD, B, BOS, BU, BD>,
): FpResult<F> {
    val bSpec = fSpec.dFloatSpec
    val bInt = bSpec.intSpec
    val one = bInt.one

    val xy = bSpec.mul(fSpec.widen(x), fSpec.widen(y))
    val zb = fSpec.widen(z)
    var result = bSpec.add(xy, zb)
    var ui = bSpec.toBits(result)
    val re = bSpec.ex(result)

    val precDiff = bSpec.sigBits - fSpec.sigBits
    val excessPrec = bInt.bitAnd(ui, bInt.sub(bInt.shlU32(one, precDiff), one))
    val halfway = bInt.shlU32(one, precDiff - 1u)

    if (!bInt.eq(excessPrec, halfway) ||
        re == bSpec.expSat ||
        (bSpec.ieeeEq(bSpec.sub(result, xy), zb) && bSpec.ieeeEq(bSpec.sub(result, zb), xy)) ||
        round != Round.Nearest
    ) {
        val minInexactExp = (bSpec.expBias.toInt() + fSpec.expMinSubnorm).toUInt()
        val maxInexactExp = (bSpec.expBias.toInt() + fSpec.expMin).toUInt()
        var status = Status.OK
        if (re in minInexactExp until maxInexactExp && status.inexact()) {
            status = status.withInexact(false)
            result = bSpec.add(xy, zb)
            status = if (status.inexact()) status.withUnderflow(true) else status.withInexact(true)
        }
        return FpResult.new(bSpec.narrow(result), status)
    }

    val neg = !bInt.eq(bInt.shrU32(ui, bSpec.bits - 1u), bInt.zero)
    val err =
        if (neg == bSpec.ieeeGt(zb, xy)) {
            bSpec.add(bSpec.sub(xy, result), zb)
        } else {
            bSpec.add(bSpec.sub(zb, result), xy)
        }
    ui =
        if (neg == bSpec.ieeeLt(err, bSpec.zero)) {
            bInt.add(ui, one)
        } else {
            bInt.sub(ui, one)
        }
    return FpResult.ok(bSpec.narrow(bSpec.fromBits(ui)))
}

internal fun fmaWideRound(
    x: F16,
    y: F16,
    z: F16,
    round: Round,
): FpResult<F16> = fmaWideRound(x, y, z, round, F16Spec)

internal fun fmaWideRound(
    x: Float,
    y: Float,
    z: Float,
    round: Round,
): FpResult<Float> = fmaWideRound(x, y, z, round, F32Spec)

internal fun fmaWideRound(
    x: Double,
    y: Double,
    z: Double,
    round: Round,
): FpResult<Double> = fmaWideRound(x, y, z, round, F64Spec)
