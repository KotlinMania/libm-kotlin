// port-lint: source math/generic/rint.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.rint

import io.github.kotlinmania.libm.math.support.env.FpResult
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * IEEE 754-2019 `roundToIntegralExact`.
 */
internal fun <F, OS, U, D> rintRound(
    x: F,
    @Suppress("UNUSED_PARAMETER") round: Round,
    spec: FloatSpec<F, OS, U, D>,
): FpResult<F> {
    val toint = spec.div(spec.one, spec.epsilon)
    val e = spec.ex(x)
    val positive = spec.isSignPositive(x)

    val res =
        if (e >= spec.expBias + spec.sigBits) {
            x
        } else {
            val y =
                if (positive) {
                    spec.sub(spec.add(x, toint), toint)
                } else {
                    spec.add(spec.sub(x, toint), toint)
                }
            if (spec.ieeeEq(y, spec.zero)) {
                if (positive) spec.zero else spec.negZero
            } else {
                y
            }
        }

    return FpResult.ok(res)
}

internal fun rintRound(
    x: F16,
    round: Round,
): FpResult<F16> = rintRound(x, round, F16Spec)

internal fun rintRound(
    x: Float,
    round: Round,
): FpResult<Float> = rintRound(x, round, F32Spec)

internal fun rintRound(
    x: Double,
    round: Round,
): FpResult<Double> = rintRound(x, round, F64Spec)

internal fun rintRound(
    x: F128,
    round: Round,
): FpResult<F128> = rintRound(x, round, F128Spec)
