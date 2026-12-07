// port-lint: source math/generic/ceil.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.ceil

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> ceil(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): F = ceilStatus(x, spec).value

internal fun <F, OS, U, D> ceilStatus(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): FpResult<F> {
    val iSpec = spec.intSpec
    val zero = iSpec.zero

    var ix = spec.toBits(x)
    val e = spec.expUnbiased(x)

    if (e >= spec.sigBits.toInt()) {
        return FpResult.ok(x)
    }

    val status: Status
    val res =
        if (e >= 0) {
            val m = iSpec.shrU32(spec.sigMask, e.toUInt())
            if (iSpec.eq(iSpec.bitAnd(ix, m), zero)) {
                return FpResult.ok(x)
            }
            status = Status.INEXACT
            if (spec.isSignPositive(x)) {
                ix = iSpec.add(ix, m)
            }
            ix = iSpec.bitAnd(ix, iSpec.bitNot(m))
            spec.fromBits(ix)
        } else {
            status =
                if (iSpec.eq(iSpec.bitAnd(ix, spec.sigMask), zero)) {
                    Status.OK
                } else {
                    Status.INEXACT
                }
            if (spec.isSignNegative(x)) {
                spec.negZero
            } else if (!iSpec.eq(iSpec.shlU32(ix, 1u), zero)) {
                spec.one
            } else {
                x
            }
        }

    return FpResult.new(res, status)
}

internal fun ceil(x: F16): F16 = ceil(x, F16Spec)

internal fun ceil(x: Float): Float = ceil(x, F32Spec)

internal fun ceil(x: Double): Double = ceil(x, F64Spec)

internal fun ceil(x: F128): F128 = ceil(x, F128Spec)

internal fun ceilStatus(x: F16): FpResult<F16> = ceilStatus(x, F16Spec)

internal fun ceilStatus(x: Float): FpResult<Float> = ceilStatus(x, F32Spec)

internal fun ceilStatus(x: Double): FpResult<Double> = ceilStatus(x, F64Spec)

internal fun ceilStatus(x: F128): FpResult<F128> = ceilStatus(x, F128Spec)
