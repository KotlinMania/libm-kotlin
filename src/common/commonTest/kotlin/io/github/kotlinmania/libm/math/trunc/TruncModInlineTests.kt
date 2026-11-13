// port-lint: tests math/trunc.rs
package io.github.kotlinmania.libm.math.trunc

import kotlin.test.Test
import kotlin.test.assertEquals

class TruncModInlineTests {
    @Test
    fun sanityCheck() {
        assertEquals(1.0f, truncf(1.1f))
    }
}
