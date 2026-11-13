// port-lint: tests math/j1f.rs
package io.github.kotlinmania.libm.math.j1f

import io.github.kotlinmania.libm.math.support.floattraits.f32Round
import kotlin.test.Test
import kotlin.test.assertEquals

class J1fInlineTests {
    @Test
    fun testJ1f2488() {
        // 0x401F3E49
        assertEquals(f32Round(0.49999475f), j1f(f32Round(2.4881766f)))
    }

    @Test
    fun testY1f2002() {
        // Allow 1-ULP excess-precision difference on targets evaluating f32 polynomials in wider precision (e.g. x87 / JS Number).
        val res = y1f(f32Round(2.0000002f))
        if (res == f32Round(-0.10703231f)) {
            return
        }
        assertEquals(f32Round(-0.10703229f), res)
    }
}
