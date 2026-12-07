// port-lint: source math/generic/fminimum_num.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fminimumnum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2019 `minimumNumber`. */
internal fun <F, OS, U, D> fminimumNum(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res =
        if (spec.isNan(y) || spec.ieeeLt(x, y) || (spec.biteq(x, spec.negZero) && spec.isSignPositive(y))) {
            x
        } else {
            y
        }
    return spec.mul(res, spec.one)
}

internal fun fminimumNum(
    x: F16,
    y: F16,
): F16 = fminimumNum(x, y, F16Spec)

internal fun fminimumNum(
    x: Float,
    y: Float,
): Float = fminimumNum(x, y, F32Spec)

internal fun fminimumNum(
    x: Double,
    y: Double,
): Double = fminimumNum(x, y, F64Spec)

internal fun fminimumNum(
    x: F128,
    y: F128,
): F128 = fminimumNum(x, y, F128Spec)
