// port-lint: source math/expf.rs
package io.github.kotlinmania.libm.math.expf

import io.github.kotlinmania.libm.math.scalbn.scalbnf

internal val HALF: FloatArray = floatArrayOf(0.5f, -0.5f)

internal val LN2_HI: Float = 6.9314575195e-01f

// 0x3f317200
internal val LN2_LO: Float = 1.4286067653e-06f

// 0x35bfbe8e
internal val INV_LN2: Float = 1.4426950216e00f

// 0x3fb8aa3b
//
// Domain [-0.34568, 0.34568], range ~[-4.278e-9, 4.447e-9]:
// |x*(exp(x)+1)/(exp(x)-1) - p(x)| < 2**-27.74
//
internal val P1: Float = 1.6666625440e-1f

// 0xaaaa8f.0p-26
internal val P2: Float = -2.7667332906e-3f

// -0xb55215.0p-32

/**
 * Exponential, base *e* (f32)
 *
 * Calculate the exponential of `x`, that is, *e* raised to the power `x`
 * (where *e* is the base of the natural system of logarithms, approximately 2.71828).
 */
public fun expf(x: Float): Float {
    var x1 = x
    val x1p127 = Float.fromBits(0x7f000000)
    // 0x1p127f === 2 ^ 127
    val x1p126 = Float.fromBits(0x800000)
    // 0x1p-126f === 2 ^ -126  // original 0x1p-149f    ???????????
    var hx = x1.toRawBits().toUInt()
    val sign = (hx shr 31).toInt()
    // sign bit of x
    val signb: Boolean = sign != 0
    hx = hx and 0x7fffffffu
    // high word of |x|
    // special cases
    if (hx >= 0x42aeac50u) {
        // if |x| >= -87.33655f or NaN
        if (hx > 0x7f800000u) {
            // NaN
            return x1
        }
        if ((hx >= 0x42b17218u) && (!signb)) {
            // x >= 88.722839f
            // overflow
            x1 *= x1p127
            return x1
        }
        if (signb) {
            io.github.kotlinmania.libm.math
                .forceEval(-x1p126 / x1)
            if (hx >= 0x42cff1b5u) {
                // x <= -103.972084f
                return 0.0f
            }
        }
    }
    // argument reduction
    val k: Int
    val hi: Float
    val lo: Float
    if (hx > 0x3eb17218u) {
        // if |x| > 0.5 ln2
        if (hx > 0x3f851592u) {
            // if |x| > 1.5 ln2
            k = (INV_LN2 * x1 + HALF[sign]).toInt()
        } else {
            k = 1 - sign - sign
        }
        val kf = k.toFloat()
        hi = x1 - kf * LN2_HI
        // k*ln2hi is exact here
        lo = kf * LN2_LO
        x1 = hi - lo
    } else if (hx > 0x39000000u) {
        // |x| > 2**-14
        k = 0
        hi = x1
        lo = 0.0f
    } else {
        io.github.kotlinmania.libm.math
            .forceEval(x1p127 + x1)
        return 1.0f + x1
    }
    // x is now in primary range
    val xx = x1 * x1
    val c = x1 - xx * (P1 + xx * P2)
    val y = 1.0f + (x1 * c / (2.0f - c) - lo + hi)
    return if (k == 0) {
        y
    } else {
        scalbnf(y, k)
    }
}
