// port-lint: source math/sqrt.rs
package io.github.kotlinmania.libm.math.sqrt

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * The square root of `x` (f16).
 */
public fun sqrtf16(x: F16): F16 =
    io.github.kotlinmania.libm.math.generic.sqrt
        .sqrt(x)

/**
 * The square root of `x` (f32).
 */
public fun sqrtf(x: Float): Float =
    io.github.kotlinmania.libm.math.generic.sqrt
        .sqrt(x)

/**
 * The square root of `x` (f64).
 */
public fun sqrt(x: Double): Double =
    io.github.kotlinmania.libm.math.generic.sqrt
        .sqrt(x)

/**
 * The square root of `x` (f128).
 */
public fun sqrtf128(x: F128): F128 =
    io.github.kotlinmania.libm.math.generic.sqrt
        .sqrt(x)
