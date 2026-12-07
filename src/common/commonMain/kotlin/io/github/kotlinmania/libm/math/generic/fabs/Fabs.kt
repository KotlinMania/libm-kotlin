// port-lint: source math/generic/fabs.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.fabs

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** Absolute value. */
internal fun <F, OS, U, D> fabs(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val iSpec = spec.intSpec
    val absMask = iSpec.bitNot(spec.signMask)
    return spec.fromBits(iSpec.bitAnd(spec.toBits(x), absMask))
}

internal fun fabs(x: F16): F16 = fabs(x, F16Spec)

internal fun fabs(x: Float): Float = fabs(x, F32Spec)

internal fun fabs(x: Double): Double = fabs(x, F64Spec)

internal fun fabs(x: F128): F128 = fabs(x, F128Spec)
