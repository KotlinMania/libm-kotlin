// port-lint: source math/rint.rs
package io.github.kotlinmania.libm.math.rint

import io.github.kotlinmania.libm.math.generic.rint.rintRound
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Round `x` to the nearest integer, breaking ties toward even (f16).
 */
public fun rintf16(x: F16): F16 = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even (f32).
 */
public fun rintf(x: Float): Float = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even (f64).
 */
public fun rint(x: Double): Double = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even (f128).
 */
public fun rintf128(x: F128): F128 = rintRound(x, Round.Nearest).value
