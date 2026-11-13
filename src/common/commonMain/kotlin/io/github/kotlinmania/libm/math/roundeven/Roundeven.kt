// port-lint: source math/roundeven.rs
package io.github.kotlinmania.libm.math.roundeven

import io.github.kotlinmania.libm.math.generic.rint.rintRound
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Round `x` to the nearest integer, breaking ties toward even. This is IEEE 754
 * `roundToIntegralTiesToEven` (f16).
 */
public fun roundevenf16(x: F16): F16 = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even. This is IEEE 754
 * `roundToIntegralTiesToEven` (f32).
 */
public fun roundevenf(x: Float): Float = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even. This is IEEE 754
 * `roundToIntegralTiesToEven` (f64).
 */
public fun roundeven(x: Double): Double = rintRound(x, Round.Nearest).value

/**
 * Round `x` to the nearest integer, breaking ties toward even. This is IEEE 754
 * `roundToIntegralTiesToEven` (f128).
 */
public fun roundevenf128(x: F128): F128 = rintRound(x, Round.Nearest).value
