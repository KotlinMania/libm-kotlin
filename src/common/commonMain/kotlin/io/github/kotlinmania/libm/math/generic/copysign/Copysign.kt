// port-lint: source math/generic/copysign.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.generic.copysign

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16

/** Copy the sign of `y` to `x`. */
internal fun <F, OS, U, D> copysign(
    x: F,
    y: F,
    spec: FloatSpec<F, OS, U, D>,
): F {
    val iSpec = spec.intSpec
    var ux = spec.toBits(x)
    val uy = spec.toBits(y)
    ux = iSpec.bitAnd(ux, iSpec.bitNot(spec.signMask))
    ux = iSpec.bitOr(ux, iSpec.bitAnd(uy, spec.signMask))
    return spec.fromBits(ux)
}

internal fun copysign(
    x: F16,
    y: F16,
): F16 = copysign(x, y, F16Spec)

internal fun copysign(
    x: Float,
    y: Float,
): Float = copysign(x, y, F32Spec)

internal fun copysign(
    x: Double,
    y: Double,
): Double = copysign(x, y, F64Spec)

internal fun copysign(
    x: F128,
    y: F128,
): F128 = copysign(x, y, F128Spec)
