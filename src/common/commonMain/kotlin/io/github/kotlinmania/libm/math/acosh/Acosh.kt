// port-lint: source math/acosh.rs
package io.github.kotlinmania.libm.math.acosh

import io.github.kotlinmania.libm.math.log.log
import io.github.kotlinmania.libm.math.log1p.log1p
import io.github.kotlinmania.libm.math.sqrt.sqrt

internal val LN2: Double = 0.693147180559945309417232121458176568

// 0x3fe62e42,  0xfefa39ef

/**
 * Inverse hyperbolic cosine (f64)
 *
 * Calculates the inverse hyperbolic cosine of `x`.
 * Is defined as `log(x + sqrt(x * x - 1))`.
 * `x` must be a number greater than or equal to 1.
 */
public fun acosh(x: Double): Double {
    val u = x.toRawBits().toULong()
    val e = ((u shr 52).toInt()) and 0x7ff
    // x < 1 domain error is handled in the called functions
    if (e < 0x3ff + 1) {
        // |x| < 2, up to 2ulp error in [1,1.125]
        return log1p(x - 1.0 + sqrt((x - 1.0) * (x - 1.0) + 2.0 * (x - 1.0)))
    }
    if (e < 0x3ff + 26) {
        // |x| < 0x1p26
        return log(2.0 * x - 1.0 / (x + sqrt(x * x - 1.0)))
    }
    // |x| >= 0x1p26 or nan
    return log(x) + LN2
}
