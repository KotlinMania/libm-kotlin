// port-lint: source math/asinf.rs
package io.github.kotlinmania.libm.math.asinf

import io.github.kotlinmania.libm.math.fabs.fabsf
import io.github.kotlinmania.libm.math.sqrt.sqrt
import io.github.kotlinmania.libm.math.support.floattraits.f32Round

internal val PIO2: Double = 1.570796326794896558e00

// coefficients for R(x^2)
internal val P_S0: Float = 1.6666586697e-01f

internal val P_S1: Float = -4.2743422091e-02f

internal val P_S2: Float = -8.6563630030e-03f

internal val Q_S1: Float = -7.0662963390e-01f

internal fun r(z: Float): Float {
    val p = z * (P_S0 + z * (P_S1 + z * P_S2))
    val q = 1.0f + z * Q_S1
    return p / q
}

/**
 * Arcsine (f32)
 *
 * Computes the inverse sine (arc sine) of the argument `x`.
 * Arguments to asin must be in the range -1 to 1.
 * Returns values in radians, in the range of -pi/2 to pi/2.
 */
public fun asinf(x: Float): Float {
    var x1 = x
    val x1p120 = Double.fromBits(0x3870000000000000L)
    // 0x1p-120 === 2 ^ (-120)
    val hx = x1.toRawBits().toUInt()
    val ix = hx and 0x7fffffffu
    if (ix >= 0x3f800000u) {
        // |x| >= 1
        if (ix == 0x3f800000u) {
            // |x| == 1
            return f32Round(((x1.toDouble()) * PIO2 + x1p120).toFloat())
            // asin(+-1) = +-pi/2 with inexact
        }
        return f32Round(0.0f / (x1 - x1))
        // asin(|x|>1) is NaN
    }
    if (ix < 0x3f000000u) {
        // |x| < 0.5
        // if 0x1p-126 <= |x| < 0x1p-12, avoid raising underflow
        if ((0x00800000u until 0x39800000u).contains(ix)) {
            return x1
        }
        return f32Round(x1 + x1 * r(x1 * x1))
    }
    // 1 > |x| >= 0.5
    val z = f32Round((1.0f - fabsf(x1)) * 0.5f)
    val s = sqrt(z.toDouble())
    x1 = f32Round((PIO2 - 2.0 * (s + s * (r(z).toDouble()))).toFloat())
    return if ((hx shr 31) != 0u) {
        -x1
    } else {
        x1
    }
}
