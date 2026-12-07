// port-lint: source math/generic/fmaximum.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmaximum

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** IEEE 754-2019 `maximum`. */
internal fun <F, OS, U, D> fmaximum(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val res =
        when {
            spec.isNan(x) -> x
            spec.isNan(y) -> y
            spec.ieeeGt(x, y) || (spec.biteq(y, spec.negZero) && spec.isSignPositive(x)) -> x
            else -> y
        }
    return spec.mul(res, spec.one)
}

internal fun fmaximum(
    x: F16,
    y: F16,
): F16 = fmaximum(x, y, F16Spec)

internal fun fmaximum(
    x: Float,
    y: Float,
): Float = fmaximum(x, y, F32Spec)

internal fun fmaximum(
    x: Double,
    y: Double,
): Double = fmaximum(x, y, F64Spec)

internal fun fmaximum(
    x: F128,
    y: F128,
): F128 = fmaximum(x, y, F128Spec)
