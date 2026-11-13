// port-lint: source math/generic/fma.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fma

import io.github.kotlinmania.libm.math.generic.scalbn.scalbn
import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Fused multiply-add that works when there is not a larger float size available.
 * Computes `(x * y) + z`.
 */
internal fun <F, OS, U, D> fmaRound(
    x: F,
    y: F,
    z: F,
    @Suppress("UNUSED_PARAMETER") round: Round,
    spec: FloatSpec<F, OS, U, D>,
): FpResult<F> {
    val iSpec = spec.intSpec
    val sSpec = spec.signedIntSpec
    val one = iSpec.one
    val zero = iSpec.zero

    val nx = fromFloatNorm(x, spec)
    val ny = fromFloatNorm(y, spec)
    val nz = fromFloatNorm(z, spec)

    if (nx.isZeroNanInf || ny.isZeroNanInf) {
        return FpResult.ok(spec.add(spec.mul(x, y), z))
    }

    if (nz.isZeroNanInf) {
        if (nz.isZero) {
            return FpResult.ok(spec.mul(x, y))
        }
        return FpResult.ok(z)
    }

    val zhi: U
    val zlo: U
    val prod = iSpec.dSpec.loHi(iSpec.widenMul(nx.m, ny.m))
    var rlo = prod.first
    var rhi = prod.second

    var e = nx.e + ny.e
    var d = nz.e - e
    val sbits = spec.bits.toInt()

    if (d > 0) {
        if (d < sbits) {
            zlo = iSpec.shlI32(nz.m, d)
            zhi = iSpec.shrI32(nz.m, sbits - d)
        } else {
            zlo = zero
            zhi = nz.m
            d -= sbits
            e = nz.e - sbits
            if (d == 0) {
                // Exactly sbits, nothing to do
            } else if (d < sbits) {
                val rloPrev = rlo
                rlo = iSpec.bitOr(iSpec.shlI32(rhi, sbits - d), iSpec.shrI32(rloPrev, d))
                val sticky = iSpec.fromBool(!iSpec.eq(iSpec.shlI32(rloPrev, sbits - d), zero))
                rlo = iSpec.bitOr(rlo, sticky)
                rhi = iSpec.shrI32(rhi, d)
            } else {
                rlo = one
                rhi = zero
            }
        }
    } else {
        zhi = zero
        d = -d
        zlo =
            if (d == 0) {
                nz.m
            } else if (d < sbits) {
                val sticky = iSpec.fromBool(!iSpec.eq(iSpec.shlI32(nz.m, sbits - d), zero))
                iSpec.bitOr(iSpec.shrI32(nz.m, d), sticky)
            } else {
                one
            }
    }

    var neg = nx.neg xor ny.neg
    val samesign = (!neg) xor nz.neg
    var rhiNonzero = true

    if (samesign) {
        rlo = iSpec.wrappingAdd(rlo, zlo)
        val carry = iSpec.fromBool(iSpec.cmp(rlo, zlo) < 0)
        rhi = iSpec.wrappingAdd(rhi, iSpec.wrappingAdd(zhi, carry))
    } else {
        val subRes = iSpec.overflowingSub(rlo, zlo)
        rlo = subRes.first
        val borrow = subRes.second
        rhi = iSpec.wrappingSub(rhi, iSpec.wrappingAdd(zhi, iSpec.fromBool(borrow)))
        if (!iSpec.eq(iSpec.shrU32(rhi, spec.bits - 1u), zero)) {
            rlo = iSpec.wrappingNeg(rlo)
            rhi = iSpec.wrappingSub(iSpec.wrappingNeg(rhi), iSpec.fromBool(!iSpec.eq(rlo, zero)))
            neg = !neg
        }
        rhiNonzero = !iSpec.eq(rhi, zero)
    }

    if (rhiNonzero) {
        e += sbits
        d = iSpec.leadingZeros(rhi).toInt() - 1
        rhi = iSpec.bitOr(iSpec.shlI32(rhi, d), iSpec.shrI32(rlo, sbits - d))
        rhi = iSpec.bitOr(rhi, iSpec.fromBool(!iSpec.eq(iSpec.shlI32(rlo, d), zero)))
    } else if (!iSpec.eq(rlo, zero)) {
        d = iSpec.leadingZeros(rlo).toInt() - 1
        rhi =
            if (d < 0) {
                iSpec.bitOr(iSpec.shrU32(rlo, 1u), iSpec.bitAnd(rlo, one))
            } else {
                iSpec.shlI32(rlo, d)
            }
    } else {
        return FpResult.ok(spec.add(spec.mul(x, y), z))
    }

    e -= d

    var i = iSpec.toSigned(rhi)
    if (neg) {
        i = sSpec.wrappingNeg(i)
    }

    var r = spec.fromSignedIntLossy(i)
    val maxPow = spec.bits - 1u + spec.expBias
    var status = Status.OK

    if (e < -(maxPow.toInt() - 2)) {
        if (e == -(maxPow.toInt() - 1)) {
            var c = spec.fromParts(false, maxPow, zero)
            if (neg) {
                c = spec.neg(c)
            }
            if (spec.ieeeEq(r, c)) {
                status = status.withUnderflow(true)
                r = spec.copysign(spec.minPositiveNormal, r)
                return FpResult.new(r, status)
            }
            if (!iSpec.eq(iSpec.shlU32(rhi, spec.sigBits + 1u), zero)) {
                val iu =
                    iSpec.bitOr(
                        iSpec.bitOr(iSpec.shrU32(rhi, 1u), iSpec.bitAnd(rhi, one)),
                        iSpec.shlU32(one, spec.bits - 2u),
                    )
                i = iSpec.toSigned(iu)
                if (neg) {
                    i = sSpec.wrappingNeg(i)
                }
                r = spec.fromSignedIntLossy(i)
                r = spec.sub(spec.mul(spec.fromI8(2), r), c)
                status = status.withUnderflow(true)
            }
        } else {
            d = spec.expBits.toInt() - 1
            val sticky = iSpec.fromBool(!iSpec.eq(iSpec.shlI32(rhi, spec.bits.toInt() - d), zero))
            i = iSpec.toSigned(iSpec.shlI32(iSpec.bitOr(iSpec.shrI32(rhi, d), sticky), d))
            if (neg) {
                i = sSpec.wrappingNeg(i)
            }
            r = spec.fromSignedIntLossy(i)
        }
    }

    return FpResult.new(scalbn(r, e, spec), status)
}

private class Norm<U>(
    val m: U,
    val e: Int,
    val neg: Boolean,
    val isZeroNanInf: Boolean,
    val isZero: Boolean,
)

private fun <F, OS, U, D> fromFloatNorm(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): Norm<U> {
    val iSpec = spec.intSpec
    val expUnbias = spec.expBias + spec.sigBits + 1u
    val zeroInfNan = (spec.expSat - expUnbias).toInt()

    var ix = spec.toBits(x)
    var e = spec.ex(x).toInt()
    val neg = spec.isSignNegative(x)
    if (e == 0) {
        val scaleI = spec.bits - 1u
        val scaleF = spec.fromParts(false, scaleI + spec.expBias, iSpec.zero)
        val scaled = spec.mul(x, scaleF)
        ix = spec.toBits(scaled)
        e = spec.ex(scaled).toInt()
        e =
            if (e == 0) {
                1 shl spec.expBits.toInt()
            } else {
                e - scaleI.toInt()
            }
    }

    e -= expUnbias.toInt()
    ix = iSpec.bitAnd(ix, spec.sigMask)
    ix = iSpec.bitOr(ix, spec.implicitBit)
    ix = iSpec.shlU32(ix, 1u)

    return Norm(
        m = ix,
        e = e,
        neg = neg,
        isZeroNanInf = e >= zeroInfNan,
        isZero = e > zeroInfNan,
    )
}

internal fun fmaRound(
    x: F16,
    y: F16,
    z: F16,
    round: Round,
): FpResult<F16> = fmaRound(x, y, z, round, F16Spec)

internal fun fmaRound(
    x: Float,
    y: Float,
    z: Float,
    round: Round,
): FpResult<Float> = fmaRound(x, y, z, round, F32Spec)

internal fun fmaRound(
    x: Double,
    y: Double,
    z: Double,
    round: Round,
): FpResult<Double> = fmaRound(x, y, z, round, F64Spec)

internal fun fmaRound(
    x: F128,
    y: F128,
    z: F128,
    round: Round,
): FpResult<F128> = fmaRound(x, y, z, round, F128Spec)
