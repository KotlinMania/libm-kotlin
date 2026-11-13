// port-lint: source math/fmod.rs
package io.github.kotlinmania.libm.math.fmod

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Calculate the floating-point remainder of `x / y` (f16).
 */
public fun fmodf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fmod
        .fmod(x, y)

/**
 * Calculate the floating-point remainder of `x / y` (f32).
 */
public fun fmodf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fmod
        .fmod(x, y)

/**
 * Calculate the floating-point remainder of `x / y` (f64).
 */
public fun fmod(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fmod
        .fmod(x, y)

/**
 * Calculate the floating-point remainder of `x / y` (f128).
 */
public fun fmodf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fmod
        .fmod(x, y)
