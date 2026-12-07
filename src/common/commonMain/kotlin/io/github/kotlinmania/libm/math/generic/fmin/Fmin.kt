// port-lint: source math/generic/fmin.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmin

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2008 `minNum`. */
internal fun <F, OS, U, D> fmin(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res = if (spec.isNan(y) || spec.ieeeLt(x, y)) x else y
    return spec.mul(res, spec.one)
}

internal fun fmin(
    x: F16,
    y: F16,
): F16 = fmin(x, y, F16Spec)

internal fun fmin(
    x: Float,
    y: Float,
): Float = fmin(x, y, F32Spec)

internal fun fmin(
    x: Double,
    y: Double,
): Double = fmin(x, y, F64Spec)

internal fun fmin(
    x: F128,
    y: F128,
): F128 = fmin(x, y, F128Spec)
