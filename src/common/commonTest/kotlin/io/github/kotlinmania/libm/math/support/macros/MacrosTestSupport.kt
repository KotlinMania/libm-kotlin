// port-lint: tests math/support/macros.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.macros

import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.hexfloat.fmtAnyHex
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import kotlin.test.assertTrue

internal fun <F, OS, U, D> assertBiteqSpec(
    left: F,
    right: F,
    spec: FloatSpec<F, OS, U, D>,
    context: String = "",
) {
    val ok = spec.biteq(left, right)
    if (!ok) {
        val prefix = if (context.isEmpty()) "" else "$context\n"
        val lHex = fmtAnyHex(left, spec)
        val rHex = fmtAnyHex(right, spec)
        val lBits = spec.toBits(left)
        val rBits = spec.toBits(right)
        assertTrue(
            false,
            "${prefix}biteq failed:\nl: $lHex (bits=$lBits)\nr: $rHex (bits=$rBits)",
        )
    }
}

internal fun assertBiteq(
    left: F16,
    right: F16,
    context: String = "",
) {
    assertBiteqSpec(left, right, F16Spec, context)
}

internal fun assertBiteq(
    left: Float,
    right: Float,
    context: String = "",
) {
    assertBiteqSpec(left, right, F32Spec, context)
}

internal fun assertBiteq(
    left: Double,
    right: Double,
    context: String = "",
) {
    assertBiteqSpec(left, right, F64Spec, context)
}

internal fun assertBiteq(
    left: F128,
    right: F128,
    context: String = "",
) {
    assertBiteqSpec(left, right, F128Spec, context)
}

/** Exact IEEE 754 `nextUp` on `F16` matching Rust `f16::next_up`. */
internal fun f16NextUp(x: F16): F16 {
    if (F16Spec.isNan(x) || x == F16Spec.infinity) return x
    val bits = x.toBits().toUInt()
    val abs = bits and 0x7FFFu
    if (abs == 0u) return F16(0x0001u)
    val nextBits = if (bits == abs) bits + 1u else bits - 1u
    return F16(nextBits.toUShort())
}

/** Exact IEEE 754 integer power matching Rust `f32::powi`. */
internal fun powiF32(
    baseIn: Float,
    expIn: Int,
): Float {
    var base = baseIn
    val recip = expIn < 0
    var uexp: UInt = if (recip) (0u - expIn.toUInt()) else expIn.toUInt()
    var acc = 1.0f
    while (uexp > 0u) {
        if ((uexp and 1u) == 1u) {
            acc *= base
        }
        uexp = uexp shr 1
        if (uexp > 0u) {
            base *= base
        }
    }
    return if (recip) 1.0f / acc else acc
}
