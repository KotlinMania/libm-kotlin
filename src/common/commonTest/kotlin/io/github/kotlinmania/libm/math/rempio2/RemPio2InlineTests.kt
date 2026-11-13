// port-lint: tests math/rem_pio2.rs
package io.github.kotlinmania.libm.math.rempio2

import io.github.kotlinmania.libm.math.forceEval
import kotlin.test.Test
import kotlin.test.assertEquals

class RemPio2InlineTests {
    @Test
    fun testNearPi() {
        val arg1 = forceEval(3.141592025756836)
        assertEquals(
            Triple(2, -6.278329573009626e-7, -2.1125998133974653e-23),
            remPio2(arg1),
        )
        val arg2 = forceEval(3.141592033207416)
        assertEquals(
            Triple(2, -6.20382377148128e-7, -2.1125998133974653e-23),
            remPio2(arg2),
        )
        val arg3 = forceEval(3.141592144966125)
        assertEquals(
            Triple(2, -5.086236681942706e-7, -2.1125998133974653e-23),
            remPio2(arg3),
        )
        val arg4 = forceEval(3.141592979431152)
        assertEquals(
            Triple(2, 3.2584135866119817e-7, -2.1125998133974653e-23),
            remPio2(arg4),
        )
    }

    @Test
    fun testOverflowB9b847() {
        remPio2(-3054214.5490637687)
    }

    @Test
    fun testOverflow4747b9() {
        remPio2(917340800458.2274)
    }
}
