// port-lint: tests math/atan2.rs
package io.github.kotlinmania.libm.math.atan2

import io.github.kotlinmania.libm.math.atan.atan
import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals

class Atan2InlineTests {
    @Test
    fun sanityCheck() {
        assertEquals(0.0, atan2(0.0, 1.0))
        assertEquals(PI, atan2(0.0, -1.0))
        assertEquals(-PI, atan2(-0.0, -1.0))
        assertEquals(atan(3.0 / 2.0), atan2(3.0, 2.0))
        assertEquals(atan(2.0 / -1.0) + PI, atan2(2.0, -1.0))
        assertEquals(atan(-2.0 / -1.0) - PI, atan2(-2.0, -1.0))
    }
}
