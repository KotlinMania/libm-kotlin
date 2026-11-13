// port-lint: source math/fmin_fmax.rs
package io.github.kotlinmania.libm.math.fminfmax

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Return the lesser of two arguments or, if either argument is NaN, the other argument.
 */
public fun fminf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fmin
        .fmin(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, the other argument.
 */
public fun fminf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fmin
        .fmin(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, the other argument.
 */
public fun fmin(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fmin
        .fmin(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, the other argument.
 */
public fun fminf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fmin
        .fmin(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, the other argument.
 */
public fun fmaxf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fmax
        .fmax(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, the other argument.
 */
public fun fmaxf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fmax
        .fmax(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, the other argument.
 */
public fun fmax(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fmax
        .fmax(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, the other argument.
 */
public fun fmaxf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fmax
        .fmax(x, y)
