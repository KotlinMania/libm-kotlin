// port-lint: source math/round.rs
package io.github.kotlinmania.libm.math.round

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Round `x` to the nearest integer, breaking ties away from zero (f16).
 */
public fun roundf16(x: F16): F16 =
    io.github.kotlinmania.libm.math.generic.round
        .round(x)

/**
 * Round `x` to the nearest integer, breaking ties away from zero (f32).
 */
public fun roundf(x: Float): Float =
    io.github.kotlinmania.libm.math.generic.round
        .round(x)

/**
 * Round `x` to the nearest integer, breaking ties away from zero (f64).
 */
public fun round(x: Double): Double =
    io.github.kotlinmania.libm.math.generic.round
        .round(x)

/**
 * Round `x` to the nearest integer, breaking ties away from zero (f128).
 */
public fun roundf128(x: F128): F128 =
    io.github.kotlinmania.libm.math.generic.round
        .round(x)
