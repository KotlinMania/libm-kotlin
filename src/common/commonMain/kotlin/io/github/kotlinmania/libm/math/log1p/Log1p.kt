// port-lint: source math/log1p.rs
package io.github.kotlinmania.libm.math.log1p

internal val LN2_HI: Double = 6.93147180369123816490e-01

// 3fe62e42 fee00000
internal val LN2_LO: Double = 1.90821492927058770002e-10

// 3dea39ef 35793c76
internal val LG1: Double = 6.666666666666735130e-01

// 3FE55555 55555593
internal val LG2: Double = 3.999999999940941908e-01

// 3FD99999 9997FA04
internal val LG3: Double = 2.857142874366239149e-01

// 3FD24924 94229359
internal val LG4: Double = 2.222219843214978396e-01

// 3FCC71C5 1D8E78AF
internal val LG5: Double = 1.818357216161805012e-01

// 3FC74664 96CB03DE
internal val LG6: Double = 1.531383769920937332e-01

// 3FC39A09 D078C69F
internal val LG7: Double = 1.479819860511658591e-01

// 3FC2F112 DF3E5244

/**
 * The natural logarithm of 1+`x` (f64).
 */
public fun log1p(x: Double): Double {
    var ui: ULong = x.toRawBits().toULong()
    val hfsq: Double
    var f: Double = 0.0
    var c: Double = 0.0
    val s: Double
    val z: Double
    val r: Double
    val w: Double
    val t1: Double
    val t2: Double
    val dk: Double
    val hx: UInt
    var hu: UInt
    var k: Int
    hx = (ui shr 32).toUInt()
    k = 1
    if (hx < 0x3fda827au || (hx shr 31) > 0u) {
        // 1+x < sqrt(2)+
        if (hx >= 0xbff00000u) {
            // x <= -1.0
            if (x == -1.0) {
                return x /
                    io.github.kotlinmania.libm.math
                        .zeroF64()
                // log1p(-1) = -inf
            }
            return (x - x) /
                io.github.kotlinmania.libm.math
                    .zeroF64()
            // log1p(x<-1) = NaN
        }
        if (hx shl 1 < 0x3ca00000u shl 1) {
            // |x| < 2**-53
            // underflow if subnormal
            if ((hx and 0x7ff00000u) == 0u) {
                io.github.kotlinmania.libm.math
                    .forceEval(x.toFloat())
            }
            return x
        }
        if (hx <= 0xbfd2bec4u) {
            // sqrt(2)/2- <= 1+x < sqrt(2)+
            k = 0
            c = 0.0
            f = x
        }
    } else if (hx >= 0x7ff00000u) {
        return x
    }
    if (k > 0) {
        ui = (1.0 + x).toRawBits().toULong()
        hu = (ui shr 32).toUInt()
        hu += 0x3ff00000u - 0x3fe6a09eu
        k = (hu shr 20).toInt() - 0x3ff
        // correction term ~ log(1+x)-log(u), avoid underflow in c/u
        if (k < 54) {
            c =
                if (k >= 2) {
                    1.0 - (Double.fromBits((ui).toLong()) - x)
                } else {
                    x - (Double.fromBits((ui).toLong()) - 1.0)
                }
            c /= Double.fromBits((ui).toLong())
        } else {
            c = 0.0
        }
        // reduce u into [sqrt(2)/2, sqrt(2)]
        hu = (hu and 0x000fffffu) + 0x3fe6a09eu
        ui = ((hu.toULong()) shl 32) or (ui and 0xffffffffuL)
        f = Double.fromBits((ui).toLong()) - 1.0
    }
    hfsq = 0.5 * f * f
    s = f / (2.0 + f)
    z = s * s
    w = z * z
    t1 = w * (LG2 + w * (LG4 + w * LG6))
    t2 = z * (LG1 + w * (LG3 + w * (LG5 + w * LG7)))
    r = t2 + t1
    dk = k.toDouble()
    return s * (hfsq + r) + (dk * LN2_LO + c) - hfsq + f + dk * LN2_HI
}
