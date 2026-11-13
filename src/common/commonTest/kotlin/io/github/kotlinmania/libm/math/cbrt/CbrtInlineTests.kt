// port-lint: tests math/cbrt.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.cbrt

import io.github.kotlinmania.libm.math.support.floattraits.f64FromBits
import io.github.kotlinmania.libm.math.support.macros.assertBiteq
import kotlin.test.Test

class CbrtInlineTests {
    @Test
    fun spotChecks() {
        // Exposes a rounding mode problem. Ignored on i586 because of inaccurate FMA.
        assertBiteq(
            cbrt(f64FromBits(0xf7f792b28f600000uL)),
            f64FromBits(0xd29ce68655d962f3uL),
        )
    }
}
