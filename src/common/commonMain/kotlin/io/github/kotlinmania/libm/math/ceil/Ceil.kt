// port-lint: source math/ceil.rs
package io.github.kotlinmania.libm.math.ceil

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Ceil (f16)
 *
 * Finds the nearest integer greater than or equal to `x`.
 */
public fun ceilf16(x: F16): F16 =
    io.github.kotlinmania.libm.math.generic.ceil
        .ceil(x)

/**
 * Ceil (f32)
 *
 * Finds the nearest integer greater than or equal to `x`.
 */
public fun ceilf(x: Float): Float =
    io.github.kotlinmania.libm.math.generic.ceil
        .ceil(x)

/**
 * Ceil (f64)
 *
 * Finds the nearest integer greater than or equal to `x`.
 */
public fun ceil(x: Double): Double =
    io.github.kotlinmania.libm.math.generic.ceil
        .ceil(x)

/**
 * Ceil (f128)
 *
 * Finds the nearest integer greater than or equal to `x`.
 */
public fun ceilf128(x: F128): F128 =
    io.github.kotlinmania.libm.math.generic.ceil
        .ceil(x)
