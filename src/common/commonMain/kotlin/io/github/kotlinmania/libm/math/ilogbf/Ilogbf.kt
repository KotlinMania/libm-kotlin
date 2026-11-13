// port-lint: source math/ilogbf.rs
package io.github.kotlinmania.libm.math.ilogbf

internal val FP_ILOGBNAN: Int = -1 - 0x7fffffff

internal val FP_ILOGB0: Int = FP_ILOGBNAN

public fun ilogbf(x: Float): Int {
    var i = x.toRawBits().toUInt()
    val e = ((i shr 23) and 0xffu).toInt()
    return if (e == 0) {
        i = i shl 9
        if (i == 0u) {
            io.github.kotlinmania.libm.math
                .forceEval(
                    0.0f /
                        io.github.kotlinmania.libm.math
                            .zeroF32(),
                )
            return FP_ILOGB0
        }
        // subnormal x
        var e1 = -0x7f
        while ((i shr 31) == 0u) {
            e1 -= 1
            i = i shl 1
        }
        e1
    } else if (e == 0xff) {
        io.github.kotlinmania.libm.math
            .forceEval(
                0.0f /
                    io.github.kotlinmania.libm.math
                        .zeroF32(),
            )
        if ((i shl 9) != 0u) {
            FP_ILOGBNAN
        } else {
            Int.MAX_VALUE
        }
    } else {
        e - 0x7f
    }
}
