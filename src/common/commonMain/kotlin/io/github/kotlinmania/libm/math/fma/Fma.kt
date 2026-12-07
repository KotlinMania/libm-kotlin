// port-lint: source math/fma.rs
package io.github.kotlinmania.libm.math.fma

import io.github.kotlinmania.libm.math.generic.fma.fmaRound
import io.github.kotlinmania.libm.math.generic.fmawide.fmaWideRound
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

// Internal f16 fused multiply-add backing F16Spec.fma via wide f32 IEEE-754 arithmetic.
internal fun fmaf16(x: F16, y: F16, z: F16): F16 = fmaWideRound(x, y, z, Round.Nearest).value

/**
 * Floating multiply add (f32)
 *
 * Computes `(x * y) + z`, rounded as one ternary operation (i.e. calculated with infinite precision).
 */
public fun fmaf(x: Float, y: Float, z: Float): Float = fmaWideRound(x, y, z, Round.Nearest).value

/**
 * Fused multiply add (f64)
 *
 * Computes `(x * y) + z`, rounded as one ternary operation (i.e. calculated with infinite precision).
 */
public fun fma(x: Double, y: Double, z: Double): Double = fmaRound(x, y, z, Round.Nearest).value

/**
 * Fused multiply add (f128)
 *
 * Computes `(x * y) + z`, rounded as one ternary operation (i.e. calculated with infinite precision).
 */
public fun fmaf128(x: F128, y: F128, z: F128): F128 = fmaRound(x, y, z, Round.Nearest).value
