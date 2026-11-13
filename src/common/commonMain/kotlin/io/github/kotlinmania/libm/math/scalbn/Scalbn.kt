// port-lint: source math/scalbn.rs
package io.github.kotlinmania.libm.math.scalbn

import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Scale the exponent (f16).
 */
public fun scalbnf16(x: F16, n: Int): F16 =
    io.github.kotlinmania.libm.math.generic.scalbn
        .scalbn(x, n)

/**
 * Scale the exponent (f32).
 */
public fun scalbnf(x: Float, n: Int): Float =
    io.github.kotlinmania.libm.math.generic.scalbn
        .scalbn(x, n)

/**
 * Scale the exponent (f64).
 */
public fun scalbn(x: Double, n: Int): Double =
    io.github.kotlinmania.libm.math.generic.scalbn
        .scalbn(x, n)

/**
 * Scale the exponent (f128).
 */
public fun scalbnf128(x: F128, n: Int): F128 =
    io.github.kotlinmania.libm.math.generic.scalbn
        .scalbn(x, n)
