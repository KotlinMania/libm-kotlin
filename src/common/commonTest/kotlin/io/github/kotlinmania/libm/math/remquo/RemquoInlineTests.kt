// port-lint: tests math/remquo.rs
package io.github.kotlinmania.libm.math.remquo

import kotlin.test.Test
import kotlin.test.assertTrue

class RemquoInlineTests {
    @Test
    fun testQOverflow() {
        // 0xc000000000000001, 0x04c0000000000004
        val res = remquo(-2.0000000000000004, 8.406091369059082e-286)
        assertTrue(!res.remainder.isNaN())
    }
}
