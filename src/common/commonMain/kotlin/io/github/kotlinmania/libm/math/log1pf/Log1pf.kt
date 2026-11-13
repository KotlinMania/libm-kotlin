// port-lint: source math/log1pf.rs
package io.github.kotlinmania.libm.math.log1pf

internal val LN2_HI: Float = 6.9313812256e-01f

// 0x3f317180
internal val LN2_LO: Float = 9.0580006145e-06f

// 0x3717f7d1
// |(log(1+s)-log(1-s))/s - Lg(s)| < 2**-34.24 (~[-4.95e-11, 4.97e-11]).
internal val LG1: Float = 0.66666662693f

// 0xaaaaaa.0p-24
internal val LG2: Float = 0.40000972152f

// 0xccce13.0p-25
internal val LG3: Float = 0.28498786688f

// 0x91e9ee.0p-25
internal val LG4: Float = 0.24279078841f

// 0xf89e26.0p-26

/**
 * The natural logarithm of 1+`x` (f32).
 */
public fun log1pf(x: Float): Float {
    var ui: UInt = x.toRawBits().toUInt()
    val hfsq: Float
    var f: Float = 0.0f
    var c: Float = 0.0f
    val s: Float
    val z: Float
    val r: Float
    val w: Float
    val t1: Float
    val t2: Float
    val dk: Float
    val ix: UInt
    var iu: UInt
    var k: Int
    ix = ui
    k = 1
    if (ix < 0x3ed413d0u || (ix shr 31) > 0u) {
        // 1+x < sqrt(2)+
        if (ix >= 0xbf800000u) {
            // x <= -1.0
            if (x == -1.0f) {
                return x /
                    io.github.kotlinmania.libm.math
                        .zeroF32()
                // log1p(-1)=+inf
            }
            return (x - x) /
                io.github.kotlinmania.libm.math
                    .zeroF32()
            // log1p(x<-1)=NaN
        }
        if (ix shl 1 < 0x33800000u shl 1) {
            // |x| < 2**-24
            // underflow if subnormal
            if ((ix and 0x7f800000u) == 0u) {
                io.github.kotlinmania.libm.math
                    .forceEval(x * x)
            }
            return x
        }
        if (ix <= 0xbe95f619u) {
            // sqrt(2)/2- <= 1+x < sqrt(2)+
            k = 0
            c = 0.0f
            f = x
        }
    } else if (ix >= 0x7f800000u) {
        return x
    }
    if (k > 0) {
        ui = (1.0f + x).toRawBits().toUInt()
        iu = ui
        iu += 0x3f800000u - 0x3f3504f3u
        k = (iu shr 23).toInt() - 0x7f
        // correction term ~ log(1+x)-log(u), avoid underflow in c/u
        if (k < 25) {
            c =
                if (k >= 2) {
                    1.0f - (Float.fromBits((ui).toInt()) - x)
                } else {
                    x - (Float.fromBits((ui).toInt()) - 1.0f)
                }
            c /= Float.fromBits((ui).toInt())
        } else {
            c = 0.0f
        }
        // reduce u into [sqrt(2)/2, sqrt(2)]
        iu = (iu and 0x007fffffu) + 0x3f3504f3u
        ui = iu
        f = Float.fromBits((ui).toInt()) - 1.0f
    }
    s = f / (2.0f + f)
    z = s * s
    w = z * z
    t1 = w * (LG2 + w * LG4)
    t2 = z * (LG1 + w * LG3)
    r = t2 + t1
    hfsq = 0.5f * f * f
    dk = k.toFloat()
    return s * (hfsq + r) + (dk * LN2_LO + c) - hfsq + f + dk * LN2_HI
}
