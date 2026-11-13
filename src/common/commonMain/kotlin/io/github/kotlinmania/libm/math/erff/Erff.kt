// port-lint: source math/erff.rs
package io.github.kotlinmania.libm.math.erff

import io.github.kotlinmania.libm.math.expf.expf
import io.github.kotlinmania.libm.math.fabs.fabsf

internal val ERX: Float = 8.4506291151e-01f

// 0x3f58560b
//
// Coefficients for approximation to  erf on [0,0.84375]
//
internal val EFX8: Float = 1.0270333290e00f

// 0x3f8375d4
internal val PP0: Float = 1.2837916613e-01f

// 0x3e0375d4
internal val PP1: Float = -3.2504209876e-01f

// 0xbea66beb
internal val PP2: Float = -2.8481749818e-02f

// 0xbce9528f
internal val PP3: Float = -5.7702702470e-03f

// 0xbbbd1489
internal val PP4: Float = -2.3763017452e-05f

// 0xb7c756b1
internal val QQ1: Float = 3.9791721106e-01f

// 0x3ecbbbce
internal val QQ2: Float = 6.5022252500e-02f

// 0x3d852a63
internal val QQ3: Float = 5.0813062117e-03f

// 0x3ba68116
internal val QQ4: Float = 1.3249473704e-04f

// 0x390aee49
internal val QQ5: Float = -3.9602282413e-06f

// 0xb684e21a
//
// Coefficients for approximation to  erf  in [0.84375,1.25]
//
internal val PA0: Float = -2.3621185683e-03f

// 0xbb1acdc6
internal val PA1: Float = 4.1485610604e-01f

// 0x3ed46805
internal val PA2: Float = -3.7220788002e-01f

// 0xbebe9208
internal val PA3: Float = 3.1834661961e-01f

// 0x3ea2fe54
internal val PA4: Float = -1.1089469492e-01f

// 0xbde31cc2
internal val PA5: Float = 3.5478305072e-02f

// 0x3d1151b3
internal val PA6: Float = -2.1663755178e-03f

// 0xbb0df9c0
internal val QA1: Float = 1.0642088205e-01f

// 0x3dd9f331
internal val QA2: Float = 5.4039794207e-01f

// 0x3f0a5785
internal val QA3: Float = 7.1828655899e-02f

// 0x3d931ae7
internal val QA4: Float = 1.2617121637e-01f

// 0x3e013307
internal val QA5: Float = 1.3637083583e-02f

// 0x3c5f6e13
internal val QA6: Float = 1.1984500103e-02f

// 0x3c445aa3
//
// Coefficients for approximation to  erfc in [1.25,1/0.35]
//
internal val RA0: Float = -9.8649440333e-03f

// 0xbc21a093
internal val RA1: Float = -6.9385856390e-01f

// 0xbf31a0b7
internal val RA2: Float = -1.0558626175e01f

// 0xc128f022
internal val RA3: Float = -6.2375331879e01f

// 0xc2798057
internal val RA4: Float = -1.6239666748e02f

// 0xc322658c
internal val RA5: Float = -1.8460508728e02f

// 0xc3389ae7
internal val RA6: Float = -8.1287437439e01f

// 0xc2a2932b
internal val RA7: Float = -9.8143291473e00f

// 0xc11d077e
internal val SA1: Float = 1.9651271820e01f

// 0x419d35ce
internal val SA2: Float = 1.3765776062e02f

// 0x4309a863
internal val SA3: Float = 4.3456588745e02f

// 0x43d9486f
internal val SA4: Float = 6.4538726807e02f

// 0x442158c9
internal val SA5: Float = 4.2900814819e02f

// 0x43d6810b
internal val SA6: Float = 1.0863500214e02f

// 0x42d9451f
internal val SA7: Float = 6.5702495575e00f

// 0x40d23f7c
internal val SA8: Float = -6.0424413532e-02f

// 0xbd777f97
//
// Coefficients for approximation to  erfc in [1/.35,28]
//
internal val RB0: Float = -9.8649431020e-03f

// 0xbc21a092
internal val RB1: Float = -7.9928326607e-01f

// 0xbf4c9dd4
internal val RB2: Float = -1.7757955551e01f

// 0xc18e104b
internal val RB3: Float = -1.6063638306e02f

// 0xc320a2ea
internal val RB4: Float = -6.3756646729e02f

// 0xc41f6441
internal val RB5: Float = -1.0250950928e03f

// 0xc480230b
internal val RB6: Float = -4.8351919556e02f

// 0xc3f1c275
internal val SB1: Float = 3.0338060379e01f

// 0x41f2b459
internal val SB2: Float = 3.2579251099e02f

// 0x43a2e571
internal val SB3: Float = 1.5367296143e03f

// 0x44c01759
internal val SB4: Float = 3.1998581543e03f

// 0x4547fdbb
internal val SB5: Float = 2.5530502930e03f

// 0x451f90ce
internal val SB6: Float = 4.7452853394e02f

// 0x43ed43a7
internal val SB7: Float = -2.2440952301e01f

// 0xc1b38712
internal fun erfc1(x: Float): Float {
    val s: Float
    val p: Float
    val q: Float
    s = fabsf(x) - 1.0f
    p = PA0 + s * (PA1 + s * (PA2 + s * (PA3 + s * (PA4 + s * (PA5 + s * PA6)))))
    q = 1.0f + s * (QA1 + s * (QA2 + s * (QA3 + s * (QA4 + s * (QA5 + s * QA6)))))
    return 1.0f - ERX - p / q
}

internal fun erfc2(ix: UInt, x: Float): Float {
    var ix1 = ix
    var x1 = x
    val s: Float
    val r: Float
    val bigS: Float
    val z: Float
    if (ix1 < 0x3fa00000u) {
        // |x| < 1.25
        return erfc1(x1)
    }
    x1 = fabsf(x1)
    s = 1.0f / (x1 * x1)
    if (ix1 < 0x4036db6du) {
        // |x| < 1/0.35
        r = RA0 + s * (RA1 + s * (RA2 + s * (RA3 + s * (RA4 + s * (RA5 + s * (RA6 + s * RA7))))))
        bigS = 1.0f + s * (SA1 + s * (SA2 + s * (SA3 + s * (SA4 + s * (SA5 + s * (SA6 + s * (SA7 + s * SA8)))))))
    } else {
        // |x| >= 1/0.35
        r = RB0 + s * (RB1 + s * (RB2 + s * (RB3 + s * (RB4 + s * (RB5 + s * RB6)))))
        bigS = 1.0f + s * (SB1 + s * (SB2 + s * (SB3 + s * (SB4 + s * (SB5 + s * (SB6 + s * SB7))))))
    }
    ix1 = x1.toRawBits().toUInt()
    z = Float.fromBits((ix1 and 0xffffe000u).toInt())
    return expf(-z * z - 0.5625f) * expf((z - x1) * (z + x1) + r / bigS) / x1
}

/**
 * Error function (f32)
 *
 * Calculates an approximation to the “error function”, which estimates
 * the probability that an observation will fall within x standard
 * deviations of the mean (assuming a normal distribution).
 */
public fun erff(x: Float): Float {
    val r: Float
    val s: Float
    val z: Float
    val y: Float
    var ix: UInt
    val sign: Int
    ix = x.toRawBits().toUInt()
    sign = (ix shr 31).toInt()
    ix = ix and 0x7fffffffu
    if (ix >= 0x7f800000u) {
        // erf(nan)=nan, erf(+-inf)=+-1
        return 1.0f - 2.0f * (sign.toFloat()) + 1.0f / x
    }
    if (ix < 0x3f580000u) {
        // |x| < 0.84375
        if (ix < 0x31800000u) {
            // |x| < 2**-28
            // avoid underflow
            return 0.125f * (8.0f * x + EFX8 * x)
        }
        z = x * x
        r = PP0 + z * (PP1 + z * (PP2 + z * (PP3 + z * PP4)))
        s = 1.0f + z * (QQ1 + z * (QQ2 + z * (QQ3 + z * (QQ4 + z * QQ5))))
        y = r / s
        return x + x * y
    }
    if (ix < 0x40c00000u) {
        // |x| < 6
        y = 1.0f - erfc2(ix, x)
    } else {
        val x1p120 = Float.fromBits(0x03800000)
        y = 1.0f - x1p120
    }
    return if (sign != 0) {
        -y
    } else {
        y
    }
}

/**
 * Complementary error function (f32)
 *
 * Calculates the complementary probability.
 * Is `1 - erf(x)`. Is computed directly, so that you can use it to avoid
 * the loss of precision that would result from subtracting
 * large probabilities (on large `x`) from 1.
 */
public fun erfcf(x: Float): Float {
    val r: Float
    val s: Float
    val z: Float
    val y: Float
    var ix: UInt
    val sign: Int
    ix = x.toRawBits().toUInt()
    sign = (ix shr 31).toInt()
    ix = ix and 0x7fffffffu
    if (ix >= 0x7f800000u) {
        // erfc(nan)=nan, erfc(+-inf)=0,2
        return 2.0f * (sign.toFloat()) + 1.0f / x
    }
    if (ix < 0x3f580000u) {
        // |x| < 0.84375
        if (ix < 0x23800000u) {
            // |x| < 2**-56
            return 1.0f - x
        }
        z = x * x
        r = PP0 + z * (PP1 + z * (PP2 + z * (PP3 + z * PP4)))
        s = 1.0f + z * (QQ1 + z * (QQ2 + z * (QQ3 + z * (QQ4 + z * QQ5))))
        y = r / s
        if (sign != 0 || ix < 0x3e800000u) {
            // x < 1/4
            return 1.0f - (x + x * y)
        }
        return 0.5f - (x - 0.5f + x * y)
    }
    if (ix < 0x41e00000u) {
        // |x| < 28
        if (sign != 0) {
            return 2.0f - erfc2(ix, x)
        } else {
            return erfc2(ix, x)
        }
    }
    val x1p120 = Float.fromBits(0x03800000)
    return if (sign != 0) {
        2.0f - x1p120
    } else {
        x1p120 * x1p120
    }
}
