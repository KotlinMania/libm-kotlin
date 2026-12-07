// port-lint: source math/generic/trunc.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.trunc

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> trunc(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): F = truncStatus(x, spec).value

internal fun <F, OS, U, D> truncStatus(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): FpResult<F> {
    val iSpec = spec.intSpec
    var xi = spec.toBits(x)
    val e = spec.expUnbiased(x)

    if (e >= spec.sigBits.toInt()) {
        return FpResult.ok(x)
    }

    val mask =
        if (e < 0) {
            spec.signMask
        } else {
            iSpec.bitNot(iSpec.shrU32(spec.sigMask, e.toUInt()))
        }

    if (iSpec.eq(iSpec.bitAnd(xi, iSpec.bitNot(mask)), iSpec.zero)) {
        return FpResult.ok(x)
    }

    val status =
        if (iSpec.eq(iSpec.bitAnd(xi, spec.sigMask), iSpec.zero)) {
            Status.OK
        } else {
            Status.INEXACT
        }
    xi = iSpec.bitAnd(xi, mask)
    return FpResult.new(spec.fromBits(xi), status)
}

internal fun trunc(x: F16): F16 = trunc(x, F16Spec)

internal fun trunc(x: Float): Float = trunc(x, F32Spec)

internal fun trunc(x: Double): Double = trunc(x, F64Spec)

internal fun trunc(x: F128): F128 = trunc(x, F128Spec)

internal fun truncStatus(x: F16): FpResult<F16> = truncStatus(x, F16Spec)

internal fun truncStatus(x: Float): FpResult<Float> = truncStatus(x, F32Spec)

internal fun truncStatus(x: Double): FpResult<Double> = truncStatus(x, F64Spec)

internal fun truncStatus(x: F128): FpResult<F128> = truncStatus(x, F128Spec)
