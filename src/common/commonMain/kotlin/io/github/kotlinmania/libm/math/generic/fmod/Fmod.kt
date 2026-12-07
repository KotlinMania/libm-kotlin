// port-lint: source math/generic/fmod.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fmod

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.inttraits.IntSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> fmod(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val iSpec = spec.intSpec
    val one = iSpec.one
    val absMask = iSpec.bitNot(spec.signMask)
    val sx = iSpec.bitAnd(spec.toBits(x), spec.signMask)
    val ux = iSpec.bitAnd(spec.toBits(x), absMask)
    val uy = iSpec.bitAnd(spec.toBits(y), absMask)

    val xNanOrInf = iSpec.eq(iSpec.bitAnd(ux, spec.expMask), spec.expMask)
    val yNanOrZero = iSpec.eq(iSpec.bitAnd(iSpec.wrappingSub(uy, one), spec.expMask), spec.expMask)
    if (xNanOrInf || yNanOrZero) {
        val xy = spec.mul(x, y)
        return spec.div(xy, xy)
    }

    if (iSpec.cmp(ux, uy) < 0) {
        return x
    }

    val (num, ex) = intoSigExp(ux, spec)
    val (div, ey) = intoSigExp(uy, spec)

    val rem = reduction(num, ex - ey, div, iSpec)

    if (iSpec.isZero(rem)) {
        return spec.fromBits(sx)
    }

    val maxShift = spec.sigBits - iSpec.ilog2(rem)
    val shift = if (ey <= maxShift) ey else maxShift
    val bits =
        iSpec.add(
            iSpec.shlU32(rem, shift),
            iSpec.shlU32(iSpec.fromU32(ey - shift), spec.sigBits),
        )
    return spec.fromBits(iSpec.add(sx, bits))
}

private fun <F, OS, U, D> intoSigExp(
    rawBits: U,
    spec: FloatSpec<F, OS, U, D>,
): Pair<U, UInt> {
    val iSpec = spec.intSpec
    val bits = iSpec.bitAnd(rawBits, iSpec.bitNot(spec.signMask))
    val sat = iSpec.checkedSub(bits, spec.implicitBit) ?: iSpec.zero
    return Pair(
        iSpec.sub(bits, iSpec.bitAnd(sat, spec.expMask)),
        iSpec.toU32Lossy(iSpec.shrU32(sat, spec.sigBits)),
    )
}

private fun <I, OS, U> reduction(
    xIn: I,
    e: UInt,
    y: I,
    iSpec: IntSpec<I, OS, U>,
): I {
    var x = iSpec.rem(xIn, y)
    var i = 0u
    while (i < e) {
        x = iSpec.shlU32(x, 1u)
        x = iSpec.checkedSub(x, y) ?: x
        i += 1u
    }
    return x
}

internal fun fmod(
    x: F16,
    y: F16,
): F16 = fmod(x, y, F16Spec)

internal fun fmod(
    x: Float,
    y: Float,
): Float = fmod(x, y, F32Spec)

internal fun fmod(
    x: Double,
    y: Double,
): Double = fmod(x, y, F64Spec)

internal fun fmod(
    x: F128,
    y: F128,
): F128 = fmod(x, y, F128Spec)
