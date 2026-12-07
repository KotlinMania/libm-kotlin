// port-lint: source math/lgammaf_r.rs
package io.github.kotlinmania.libm.math.lgammafr

import io.github.kotlinmania.libm.math.floor.floorf
import io.github.kotlinmania.libm.math.kcosf.kCosf
import io.github.kotlinmania.libm.math.ksinf.kSinf
import io.github.kotlinmania.libm.math.logf.logf

internal val PI: Float = 3.1415927410e00f

// 0x40490fdb
internal val A0: Float = 7.7215664089e-02f

// 0x3d9e233f
internal val A1: Float = 3.2246702909e-01f

// 0x3ea51a66
internal val A2: Float = 6.7352302372e-02f

// 0x3d89f001
internal val A3: Float = 2.0580807701e-02f

// 0x3ca89915
internal val A4: Float = 7.3855509982e-03f

// 0x3bf2027e
internal val A5: Float = 2.8905137442e-03f

// 0x3b3d6ec6
internal val A6: Float = 1.1927076848e-03f

// 0x3a9c54a1
internal val A7: Float = 5.1006977446e-04f

// 0x3a05b634
internal val A8: Float = 2.2086278477e-04f

// 0x39679767
internal val A9: Float = 1.0801156895e-04f

// 0x38e28445
internal val A10: Float = 2.5214456400e-05f

// 0x37d383a2
internal val A11: Float = 4.4864096708e-05f

// 0x383c2c75
internal val TC: Float = 1.4616321325e00f

// 0x3fbb16c3
internal val TF: Float = -1.2148628384e-01f

// 0xbdf8cdcd
// TT = -(tail of TF)
internal val TT: Float = 6.6971006518e-09f

// 0x31e61c52
internal val T0: Float = 4.8383611441e-01f

// 0x3ef7b95e
internal val T1: Float = -1.4758771658e-01f

// 0xbe17213c
internal val T2: Float = 6.4624942839e-02f

// 0x3d845a15
internal val T3: Float = -3.2788541168e-02f

// 0xbd064d47
internal val T4: Float = 1.7970675603e-02f

// 0x3c93373d
internal val T5: Float = -1.0314224288e-02f

// 0xbc28fcfe
internal val T6: Float = 6.1005386524e-03f

// 0x3bc7e707
internal val T7: Float = -3.6845202558e-03f

// 0xbb7177fe
internal val T8: Float = 2.2596477065e-03f

// 0x3b141699
internal val T9: Float = -1.4034647029e-03f

// 0xbab7f476
internal val T10: Float = 8.8108185446e-04f

// 0x3a66f867
internal val T11: Float = -5.3859531181e-04f

// 0xba0d3085
internal val T12: Float = 3.1563205994e-04f

// 0x39a57b6b
internal val T13: Float = -3.1275415677e-04f

// 0xb9a3f927
internal val T14: Float = 3.3552918467e-04f

// 0x39afe9f7
internal val U0: Float = -7.7215664089e-02f

// 0xbd9e233f
internal val U1: Float = 6.3282704353e-01f

// 0x3f2200f4
internal val U2: Float = 1.4549225569e00f

// 0x3fba3ae7
internal val U3: Float = 9.7771751881e-01f

// 0x3f7a4bb2
internal val U4: Float = 2.2896373272e-01f

// 0x3e6a7578
internal val U5: Float = 1.3381091878e-02f

// 0x3c5b3c5e
internal val V1: Float = 2.4559779167e00f

// 0x401d2ebe
internal val V2: Float = 2.1284897327e00f

// 0x4008392d
internal val V3: Float = 7.6928514242e-01f

// 0x3f44efdf
internal val V4: Float = 1.0422264785e-01f

// 0x3dd572af
internal val V5: Float = 3.2170924824e-03f

// 0x3b52d5db
internal val S0: Float = -7.7215664089e-02f

// 0xbd9e233f
internal val S1: Float = 2.1498242021e-01f

// 0x3e5c245a
internal val S2: Float = 3.2577878237e-01f

// 0x3ea6cc7a
internal val S3: Float = 1.4635047317e-01f

// 0x3e15dce6
internal val S4: Float = 2.6642270386e-02f

// 0x3cda40e4
internal val S5: Float = 1.8402845599e-03f

// 0x3af135b4
internal val S6: Float = 3.1947532989e-05f

// 0x3805ff67
internal val R1: Float = 1.3920053244e00f

// 0x3fb22d3b
internal val R2: Float = 7.2193557024e-01f

// 0x3f38d0c5
internal val R3: Float = 1.7193385959e-01f

// 0x3e300f6e
internal val R4: Float = 1.8645919859e-02f

// 0x3c98bf54
internal val R5: Float = 7.7794247773e-04f

// 0x3a4beed6
internal val R6: Float = 7.3266842264e-06f

// 0x36f5d7bd
internal val W0: Float = 4.1893854737e-01f

// 0x3ed67f1d
internal val W1: Float = 8.3333335817e-02f

// 0x3daaaaab
internal val W2: Float = -2.7777778450e-03f

// 0xbb360b61
internal val W3: Float = 7.9365057172e-04f

// 0x3a500cfd
internal val W4: Float = -5.9518753551e-04f

// 0xba1c065c
internal val W5: Float = 8.3633989561e-04f

// 0x3a5b3dd2
internal val W6: Float = -1.6309292987e-03f

// 0xbad5c4e8
// sin(PI*x) assuming x > 2^-100, if sin(PI*x)==0 the sign is arbitrary
internal fun sinPi(x: Float): Float {
    var x1 = x
    var y: Double
    var n: Int
    // spurious inexact if odd int
    x1 = 2.0f * (x1 * 0.5f - floorf(x1 * 0.5f))
    // x mod 2.0
    n = (x1 * 4.0f).toInt()
    n = (n + 1) / 2
    y = (x1.toDouble()) - (n.toDouble()) * 0.5
    y *= 3.14159265358979323846
    return when (n) {
        1 -> kCosf(y)
        2 -> kSinf(-y)
        3 -> -kCosf(y)
        // 0
        else -> kSinf(y)
    }
}

public data class LgammafResult(
    public val value: Float,
    public val sign: Int,
)

public fun lgammafR(x: Float): LgammafResult {
    var x1 = x
    val u = x1.toRawBits().toUInt()
    var t: Float
    val y: Float
    var z: Float
    val nadj: Float
    val p: Float
    val p1: Float
    val p2: Float
    val p3: Float
    val q: Float
    var r: Float
    val w: Float
    val ix: UInt
    val i: Int
    val sign: Boolean
    var signgam: Int
    // purge off +-inf, NaN, +-0, tiny and negative arguments
    signgam = 1
    sign = (u shr 31) != 0u
    ix = u and 0x7fffffffu
    if (ix >= 0x7f800000u) {
        return LgammafResult(x1 * x1, signgam)
    }
    if (ix < 0x35000000u) {
        // |x| < 2**-21, return -log(|x|)
        if (sign) {
            signgam = -1
            x1 = -x1
        }
        return LgammafResult(-logf(x1), signgam)
    }
    if (sign) {
        x1 = -x1
        t = sinPi(x1)
        if (t == 0.0f) {
            // -integer
            return LgammafResult(1.0f / (x1 - x1), signgam)
        }
        if (t > 0.0f) {
            signgam = -1
        } else {
            t = -t
        }
        nadj = logf(PI / (t * x1))
    } else {
        nadj = 0.0f
    }
    // purge off 1 and 2
    if (ix == 0x3f800000u || ix == 0x40000000u) {
        r = 0.0f
    } else if (ix < 0x40000000u) {
        if (ix <= 0x3f666666u) {
            // lgamma(x) = lgamma(x+1)-log(x)
            r = -logf(x1)
            if (ix >= 0x3f3b4a20u) {
                y = 1.0f - x1
                i = 0
            } else if (ix >= 0x3e6d3308u) {
                y = x1 - (TC - 1.0f)
                i = 1
            } else {
                y = x1
                i = 2
            }
        } else {
            r = 0.0f
            if (ix >= 0x3fdda618u) {
                // [1.7316,2]
                y = 2.0f - x1
                i = 0
            } else if (ix >= 0x3F9da620u) {
                // [1.23,1.73]
                y = x1 - TC
                i = 1
            } else {
                y = x1 - 1.0f
                i = 2
            }
        }
        when (i) {
            0 -> {
                z = y * y
                p1 = A0 + z * (A2 + z * (A4 + z * (A6 + z * (A8 + z * A10))))
                p2 = z * (A1 + z * (A3 + z * (A5 + z * (A7 + z * (A9 + z * A11)))))
                p = y * p1 + p2
                r += p - 0.5f * y
            }
            1 -> {
                z = y * y
                w = z * y
                p1 = T0 + w * (T3 + w * (T6 + w * (T9 + w * T12)))
                // parallel comp
                p2 = T1 + w * (T4 + w * (T7 + w * (T10 + w * T13)))
                p3 = T2 + w * (T5 + w * (T8 + w * (T11 + w * T14)))
                p = z * p1 - (TT - w * (p2 + y * p3))
                r += TF + p
            }
            2 -> {
                p1 = y * (U0 + y * (U1 + y * (U2 + y * (U3 + y * (U4 + y * U5)))))
                p2 = 1.0f + y * (V1 + y * (V2 + y * (V3 + y * (V4 + y * V5))))
                r += -0.5f * y + p1 / p2
            }
            else -> {}
        }
    } else if (ix < 0x41000000u) {
        // x < 8.0
        i = x1.toInt()
        y = x1 - (i.toFloat())
        p = y * (S0 + y * (S1 + y * (S2 + y * (S3 + y * (S4 + y * (S5 + y * S6))))))
        q = 1.0f + y * (R1 + y * (R2 + y * (R3 + y * (R4 + y * (R5 + y * R6)))))
        r = 0.5f * y + p / q
        z = 1.0f
        // lgamma(1+s) = log(s) + lgamma(s)
        // Note: In C, this was implemented using switch jumps with fallthrough.
        // Does this implementation have performance problems?
        if (i >= 7) {
            z *= y + 6.0f
        }
        if (i >= 6) {
            z *= y + 5.0f
        }
        if (i >= 5) {
            z *= y + 4.0f
        }
        if (i >= 4) {
            z *= y + 3.0f
        }
        if (i >= 3) {
            z *= y + 2.0f
            r += logf(z)
        }
    } else if (ix < 0x5c800000u) {
        // 8.0 <= x < 2**58
        t = logf(x1)
        z = 1.0f / x1
        y = z * z
        w = W0 + z * (W1 + y * (W2 + y * (W3 + y * (W4 + y * (W5 + y * W6)))))
        r = (x1 - 0.5f) * (t - 1.0f) + w
    } else {
        // 2**58 <= x <= inf
        r = x1 * (logf(x1) - 1.0f)
    }
    if (sign) {
        r = nadj - r
    }
    return LgammafResult(r, signgam)
}
