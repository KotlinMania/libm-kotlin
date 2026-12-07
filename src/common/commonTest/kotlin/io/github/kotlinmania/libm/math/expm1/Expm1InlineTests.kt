// port-lint: tests math/expm1.rs
package io.github.kotlinmania.libm.math.expm1

import kotlin.test.Test
import kotlin.test.assertEquals

class Expm1InlineTests {
    @Test
    fun sanityCheck() {
        assertEquals(2.0041660239464334, expm1(1.1))
    }
}
