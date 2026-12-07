// port-lint: source math/sinf.rs
package io.github.kotlinmania.libm.math.sinf

import io.github.kotlinmania.libm.math.kcosf.kCosf
import io.github.kotlinmania.libm.math.ksinf.kSinf
import io.github.kotlinmania.libm.math.rempio2f.remPio2f

private const val FRAC_PI_2: Double = 1.5707963267948966

// Small multiples of pi/2 rounded to double precision.
internal val S1_PIO2: Double = 1.0 * FRAC_PI_2

// 0x3FF921FB, 0x54442D18
internal val S2_PIO2: Double = 2.0 * FRAC_PI_2

// 0x400921FB, 0x54442D18
internal val S3_PIO2: Double = 3.0 * FRAC_PI_2

// 0x4012D97C, 0x7F3321D2
internal val S4_PIO2: Double = 4.0 * FRAC_PI_2

// 0x401921FB, 0x54442D18

/**
 * The sine of `x` (f32).
 *
 * `x` is specified in radians.
 */
public fun sinf(x: Float): Float {
    val x64 = x.toDouble()
    val x1p120 = Float.fromBits(0x7b800000)
    // 0x1p120f === 2 ^ 120
    var ix = x.toRawBits().toUInt()
    val sign = (ix shr 31) != 0u
    ix = ix and 0x7fffffffu
    if (ix <= 0x3f490fdau) {
        // |x| ~<= pi/4
        if (ix < 0x39800000u) {
            io.github.kotlinmania.libm.math.forceEval(
                if (ix < 0x00800000u) {
                    x / x1p120
                } else {
                    x + x1p120
                },
            )
            return x
        }
        return kSinf(x64)
    }
    if (ix <= 0x407b53d1u) {
        // |x| ~<= 5*pi/4
        if (ix <= 0x4016cbe3u) {
            // |x| ~<= 3pi/4
            if (sign) {
                return -kCosf(x64 + S1_PIO2)
            } else {
                return kCosf(x64 - S1_PIO2)
            }
        }
        return kSinf(
            if (sign) {
                -(x64 + S2_PIO2)
            } else {
                -(x64 - S2_PIO2)
            },
        )
    }
    if (ix <= 0x40e231d5u) {
        // |x| ~<= 9*pi/4
        if (ix <= 0x40afeddfu) {
            // |x| ~<= 7*pi/4
            if (sign) {
                return kCosf(x64 + S3_PIO2)
            } else {
                return -kCosf(x64 - S3_PIO2)
            }
        }
        return kSinf(
            if (sign) {
                x64 + S4_PIO2
            } else {
                x64 - S4_PIO2
            },
        )
    }
    // sin(Inf or NaN) is NaN
    if (ix >= 0x7f800000u) {
        return x - x
    }
    // general argument reduction needed
    val (n, y) = remPio2f(x)
    return when (n and 3) {
        0 -> kSinf(y)
        1 -> kCosf(y)
        2 -> kSinf(-y)
        else -> -kCosf(y)
    }
}
