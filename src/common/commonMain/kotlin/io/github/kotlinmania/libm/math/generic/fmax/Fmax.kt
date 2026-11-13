// port-lint: source math/generic/fmax.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmax

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2011 `maxNum`. */
internal fun <F, OS, U, D> fmax(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res = if (spec.isNan(x) || spec.ieeeLt(x, y)) y else x
    return spec.mul(res, spec.one)
}

internal fun fmax(
    x: F16,
    y: F16,
): F16 = fmax(x, y, F16Spec)

internal fun fmax(
    x: Float,
    y: Float,
): Float = fmax(x, y, F32Spec)

internal fun fmax(
    x: Double,
    y: Double,
): Double = fmax(x, y, F64Spec)

internal fun fmax(
    x: F128,
    y: F128,
): F128 = fmax(x, y, F128Spec)
