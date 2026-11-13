// port-lint: source math/generic/round.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.round

import io.github.kotlinmania.libm.math.generic.copysign.copysign
import io.github.kotlinmania.libm.math.generic.trunc.trunc
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

internal fun <F, OS, U, D> round(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val zero = spec.intSpec.zero
    val f0p5 = spec.fromParts(false, spec.expBias - 1u, zero)
    val f0p25 = spec.fromParts(false, spec.expBias - 2u, zero)
    val nudge = copysign(spec.sub(f0p5, spec.mul(f0p25, spec.epsilon)), x, spec)
    return trunc(spec.add(x, nudge), spec)
}

internal fun round(x: F16): F16 = round(x, F16Spec)

internal fun round(x: Float): Float = round(x, F32Spec)

internal fun round(x: Double): Double = round(x, F64Spec)

internal fun round(x: F128): F128 = round(x, F128Spec)
