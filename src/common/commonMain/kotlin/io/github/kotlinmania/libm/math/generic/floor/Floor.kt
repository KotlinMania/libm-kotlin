// port-lint: source math/generic/floor.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.floor

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> floor(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): F = floorStatus(x, spec).value

internal fun <F, OS, U, D> floorStatus(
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
            if (spec.isSignNegative(x)) {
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
            if (spec.isSignPositive(x)) {
                spec.zero
            } else if (!iSpec.eq(iSpec.shlU32(ix, 1u), zero)) {
                spec.negOne
            } else {
                x
            }
        }

    return FpResult.new(res, status)
}

internal fun floor(x: F16): F16 = floor(x, F16Spec)

internal fun floor(x: Float): Float = floor(x, F32Spec)

internal fun floor(x: Double): Double = floor(x, F64Spec)

internal fun floor(x: F128): F128 = floor(x, F128Spec)

internal fun floorStatus(x: F16): FpResult<F16> = floorStatus(x, F16Spec)

internal fun floorStatus(x: Float): FpResult<Float> = floorStatus(x, F32Spec)

internal fun floorStatus(x: Double): FpResult<Double> = floorStatus(x, F64Spec)

internal fun floorStatus(x: F128): FpResult<F128> = floorStatus(x, F128Spec)
