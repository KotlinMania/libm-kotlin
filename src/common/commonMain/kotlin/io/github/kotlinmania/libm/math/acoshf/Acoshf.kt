// port-lint: source math/acoshf.rs
package io.github.kotlinmania.libm.math.acoshf

import io.github.kotlinmania.libm.math.log1pf.log1pf
import io.github.kotlinmania.libm.math.logf.logf
import io.github.kotlinmania.libm.math.sqrt.sqrtf

internal val LN2: Float = 0.693147180559945309417232121458176568f

/**
 * Inverse hyperbolic cosine (f32)
 *
 * Calculates the inverse hyperbolic cosine of `x`.
 * Is defined as `log(x + sqrt(x * x - 1))`.
 * `x` must be a number greater than or equal to 1.
 */
public fun acoshf(x: Float): Float {
    val u = x.toRawBits().toUInt()
    val a = u and 0x7fffffffu
    if (a < 0x3f800000u + (1u shl 23)) {
        // |x| < 2, invalid if x < 1 or nan
        // up to 2ulp error in [1,1.125]
        return log1pf(x - 1.0f + sqrtf((x - 1.0f) * (x - 1.0f) + 2.0f * (x - 1.0f)))
    }
    if (a < 0x3f800000u + (12u shl 23)) {
        // |x| < 0x1p12
        return logf(2.0f * x - 1.0f / (x + sqrtf(x * x - 1.0f)))
    }
    // x >= 0x1p12
    return logf(x) + LN2
}
