// port-lint: source math/generic/scalbn.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.scalbn

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/**
 * Scale the exponent: computes `x * 2^n`.
 */
internal fun <F, OS, U, D> scalbn(
    xIn: F,
    nIn: Int,
    spec: FloatSpec<F, OS, U, D>,
): F {
    var x = xIn
    var n = nIn
    val zero = spec.intSpec.zero
    val sigTotalBits = spec.sigBits + 1u
    val expMax = spec.expMax
    val expMin = spec.expMin

    val fExpMax = spec.fromParts(false, spec.expBias shl 1, zero)
    val fExpMin = spec.fromParts(false, 1u, zero)
    val fPowSubnorm = spec.fromParts(false, sigTotalBits + spec.expBias, zero)

    if (n > expMax) {
        x = spec.mul(x, fExpMax)
        n -= expMax
        if (n > expMax) {
            x = spec.mul(x, fExpMax)
            n -= expMax
            if (n > expMax) {
                n = expMax
            }
        }
    } else if (n < expMin) {
        if (spec.bits > 16u) {
            val mul = spec.mul(fExpMin, fPowSubnorm)
            val add = -expMin - sigTotalBits.toInt()
            x = spec.mul(x, mul)
            n += add
            if (n < expMin) {
                x = spec.mul(x, mul)
                n += add
                if (n < expMin) {
                    n = expMin
                }
            }
        } else {
            val add1 = -(n + sigTotalBits.toInt()).coerceIn(expMin, sigTotalBits.toInt())
            val mul1 = spec.fromParts(false, (spec.expBias.toInt() - add1).toUInt(), zero)
            x = spec.mul(x, mul1)
            n += add1
            if (n < expMin) {
                val add2 = -(n + sigTotalBits.toInt()).coerceIn(expMin, sigTotalBits.toInt())
                val mul2 = spec.fromParts(false, (spec.expBias.toInt() - add2).toUInt(), zero)
                x = spec.mul(x, mul2)
                n += add2
                if (n < expMin) {
                    n = expMin
                }
            }
        }
    }

    val scale = spec.fromParts(false, (spec.expBias.toInt() + n).toUInt(), zero)
    return spec.mul(x, scale)
}

internal fun scalbn(
    x: F16,
    n: Int,
): F16 = scalbn(x, n, F16Spec)

internal fun scalbn(
    x: Float,
    n: Int,
): Float = scalbn(x, n, F32Spec)

internal fun scalbn(
    x: Double,
    n: Int,
): Double = scalbn(x, n, F64Spec)

internal fun scalbn(
    x: F128,
    n: Int,
): F128 = scalbn(x, n, F128Spec)
