// port-lint: source math/generic/fmaximum_num.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmaximumnum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2019 `maximumNumber`. */
internal fun <F, OS, U, D> fmaximumNum(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res =
        if (spec.isNan(x) || spec.ieeeLt(x, y) || (spec.biteq(x, spec.negZero) && spec.isSignPositive(y))) {
            y
        } else {
            x
        }
    return spec.mul(res, spec.one)
}

internal fun fmaximumNum(
    x: F16,
    y: F16,
): F16 = fmaximumNum(x, y, F16Spec)

internal fun fmaximumNum(
    x: Float,
    y: Float,
): Float = fmaximumNum(x, y, F32Spec)

internal fun fmaximumNum(
    x: Double,
    y: Double,
): Double = fmaximumNum(x, y, F64Spec)

internal fun fmaximumNum(
    x: F128,
    y: F128,
): F128 = fmaximumNum(x, y, F128Spec)
