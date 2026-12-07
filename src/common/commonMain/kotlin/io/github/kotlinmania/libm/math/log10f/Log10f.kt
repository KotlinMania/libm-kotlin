// port-lint: source math/log10f.rs
package io.github.kotlinmania.libm.math.log10f

internal val IVLN10HI: Float = 4.3432617188e-01f

// 0x3ede6000
internal val IVLN10LO: Float = -3.1689971365e-05f

// 0xb804ead9
internal val LOG10_2HI: Float = 3.0102920532e-01f

// 0x3e9a2080
internal val LOG10_2LO: Float = 7.9034151668e-07f

// 0x355427db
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
 * The base 10 logarithm of `x` (f32).
 */
public fun log10f(x: Float): Float {
    var x1 = x
    val x1p25f = Float.fromBits(0x4c000000)
    // 0x1p25f === 2 ^ 25
    var ui: UInt = x1.toRawBits().toUInt()
    val hfsq: Float
    val f: Float
    val s: Float
    val z: Float
    val r: Float
    val w: Float
    val t1: Float
    val t2: Float
    val dk: Float
    var hi: Float
    val lo: Float
    var ix: UInt
    var k: Int
    ix = ui
    k = 0
    if (ix < 0x00800000u || (ix shr 31) > 0u) {
        // x < 2**-126
        if (ix shl 1 == 0u) {
            return -1.0f / (x1 * x1)
            // log(+-0)=-inf
        }
        if ((ix shr 31) > 0u) {
            return (x1 - x1) /
                io.github.kotlinmania.libm.math
                    .zeroF32()
            // log(-#) = NaN
        }
        // subnormal number, scale up x
        k -= 25
        x1 *= x1p25f
        ui = x1.toRawBits().toUInt()
        ix = ui
    } else if (ix >= 0x7f800000u) {
        return x1
    } else if (ix == 0x3f800000u) {
        return 0.0f
    }
    // reduce x into [sqrt(2)/2, sqrt(2)]
    ix += 0x3f800000u - 0x3f3504f3u
    k += (ix shr 23).toInt() - 0x7f
    ix = (ix and 0x007fffffu) + 0x3f3504f3u
    ui = ix
    x1 = Float.fromBits((ui).toInt())
    f = x1 - 1.0f
    s = f / (2.0f + f)
    z = s * s
    w = z * z
    t1 = w * (LG2 + w * LG4)
    t2 = z * (LG1 + w * LG3)
    r = t2 + t1
    hfsq = 0.5f * f * f
    hi = f - hfsq
    ui = hi.toRawBits().toUInt()
    ui = ui and 0xfffff000u
    hi = Float.fromBits((ui).toInt())
    lo = f - hi - hfsq + s * (hfsq + r)
    dk = k.toFloat()
    return dk * LOG10_2LO + (lo + hi) * IVLN10LO + lo * IVLN10HI + hi * IVLN10HI + dk * LOG10_2HI
}
