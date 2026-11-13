// port-lint: source math/floor.rs
package io.github.kotlinmania.libm.math.floor

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Floor (f16)
 *
 * Finds the nearest integer less than or equal to `x`.
 */
public fun floorf16(x: F16): F16 =
    io.github.kotlinmania.libm.math.generic.floor
        .floor(x)

/**
 * Floor (f32)
 *
 * Finds the nearest integer less than or equal to `x`.
 */
public fun floorf(x: Float): Float =
    io.github.kotlinmania.libm.math.generic.floor
        .floor(x)

/**
 * Floor (f64)
 *
 * Finds the nearest integer less than or equal to `x`.
 */
public fun floor(x: Double): Double =
    io.github.kotlinmania.libm.math.generic.floor
        .floor(x)

/**
 * Floor (f128)
 *
 * Finds the nearest integer less than or equal to `x`.
 */
public fun floorf128(x: F128): F128 =
    io.github.kotlinmania.libm.math.generic.floor
        .floor(x)
