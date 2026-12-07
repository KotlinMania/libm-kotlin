// port-lint: source math/generic/fdim.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fdim

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> fdim(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F = if (spec.ieeeLe(x, y)) spec.zero else spec.sub(x, y)

internal fun fdim(
    x: F16,
    y: F16,
): F16 = fdim(x, y, F16Spec)

internal fun fdim(
    x: Float,
    y: Float,
): Float = fdim(x, y, F32Spec)

internal fun fdim(
    x: Double,
    y: Double,
): Double = fdim(x, y, F64Spec)

internal fun fdim(
    x: F128,
    y: F128,
): F128 = fdim(x, y, F128Spec)
