// port-lint: source math/exp10f.rs
package io.github.kotlinmania.libm.math.exp10f

import io.github.kotlinmania.libm.math.exp2.exp2
import io.github.kotlinmania.libm.math.exp2f.exp2f
import io.github.kotlinmania.libm.math.modff.modff
import io.github.kotlinmania.libm.math.support.floattraits.f32Round

internal val LN10_F32: Float = 3.32192809488736234787031942948939f

internal val LN10_F64: Double = 3.32192809488736234787031942948939

internal val P10: FloatArray = floatArrayOf(1e-7f, 1e-6f, 1e-5f, 1e-4f, 1e-3f, 1e-2f, 1e-1f, 1e0f, 1e1f, 1e2f, 1e3f, 1e4f, 1e5f, 1e6f, 1e7f)

/**
 * Calculates 10 raised to the power of `x` (f32).
 */
public fun exp10f(x: Float): Float {
    var (y, n) = modff(x)
    val u = n.toRawBits().toUInt()
    // fabsf(n) < 8 without raising invalid on nan
    if (((u shr 23) and 0xffu) < 0x7fu + 3u) {
        if (y == 0.0f) {
            return P10[n.toInt() + 7]
        }
        y = exp2f(LN10_F32 * y)
        return y * P10[n.toInt() + 7]
    }
    return f32Round(exp2(LN10_F64 * (x.toDouble())).toFloat())
}
