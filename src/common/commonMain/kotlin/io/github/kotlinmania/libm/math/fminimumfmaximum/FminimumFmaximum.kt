// port-lint: source math/fminimum_fmaximum.rs
package io.github.kotlinmania.libm.math.fminimumfmaximum

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Return the lesser of two arguments or, if either argument is NaN, NaN.
 */
public fun fminimumf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fminimum
        .fminimum(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, NaN.
 */
public fun fminimumf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fminimum
        .fminimum(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, NaN.
 */
public fun fminimum(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fminimum
        .fminimum(x, y)

/**
 * Return the lesser of two arguments or, if either argument is NaN, NaN.
 */
public fun fminimumf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fminimum
        .fminimum(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, NaN.
 */
public fun fmaximumf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fmaximum
        .fmaximum(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, NaN.
 */
public fun fmaximumf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fmaximum
        .fmaximum(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, NaN.
 */
public fun fmaximum(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fmaximum
        .fmaximum(x, y)

/**
 * Return the greater of two arguments or, if either argument is NaN, NaN.
 */
public fun fmaximumf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fmaximum
        .fmaximum(x, y)
