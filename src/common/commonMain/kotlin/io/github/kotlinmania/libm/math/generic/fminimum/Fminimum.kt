// port-lint: source math/generic/fminimum.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fminimum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2019 `minimum`. */
internal fun <F, OS, U, D> fminimum(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res =
        when {
            spec.isNan(x) -> x
            spec.isNan(y) -> y
            spec.ieeeLt(x, y) || (spec.biteq(x, spec.negZero) && spec.isSignPositive(y)) -> x
            else -> y
        }
    return spec.mul(res, spec.one)
}

internal fun fminimum(
    x: F16,
    y: F16,
): F16 = fminimum(x, y, F16Spec)

internal fun fminimum(
    x: Float,
    y: Float,
): Float = fminimum(x, y, F32Spec)

internal fun fminimum(
    x: Double,
    y: Double,
): Double = fminimum(x, y, F64Spec)

internal fun fminimum(
    x: F128,
    y: F128,
): F128 = fminimum(x, y, F128Spec)
