// port-lint: source math/fminimum_fmaximum_num.rs
package io.github.kotlinmania.libm.math.fminimumfmaximumnum

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Return the lesser of two arguments or, if one argument is NaN, the other argument.
 */
public fun fminimumNumf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fminimumnum
        .fminimumNum(x, y)

/**
 * Return the lesser of two arguments or, if one argument is NaN, the other argument.
 */
public fun fminimumNumf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fminimumnum
        .fminimumNum(x, y)

/**
 * Return the lesser of two arguments or, if one argument is NaN, the other argument.
 */
public fun fminimumNum(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fminimumnum
        .fminimumNum(x, y)

/**
 * Return the lesser of two arguments or, if one argument is NaN, the other argument.
 */
public fun fminimumNumf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fminimumnum
        .fminimumNum(x, y)

/**
 * Return the greater of two arguments or, if one argument is NaN, the other argument.
 */
public fun fmaximumNumf16(x: F16, y: F16): F16 =
    io.github.kotlinmania.libm.math.generic.fmaximumnum
        .fmaximumNum(x, y)

/**
 * Return the greater of two arguments or, if one argument is NaN, the other argument.
 */
public fun fmaximumNumf(x: Float, y: Float): Float =
    io.github.kotlinmania.libm.math.generic.fmaximumnum
        .fmaximumNum(x, y)

/**
 * Return the greater of two arguments or, if one argument is NaN, the other argument.
 */
public fun fmaximumNum(x: Double, y: Double): Double =
    io.github.kotlinmania.libm.math.generic.fmaximumnum
        .fmaximumNum(x, y)

/**
 * Return the greater of two arguments or, if one argument is NaN, the other argument.
 */
public fun fmaximumNumf128(x: F128, y: F128): F128 =
    io.github.kotlinmania.libm.math.generic.fmaximumnum
        .fmaximumNum(x, y)
