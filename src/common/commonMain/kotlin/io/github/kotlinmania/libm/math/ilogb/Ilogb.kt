// port-lint: source math/ilogb.rs
package io.github.kotlinmania.libm.math.ilogb

internal val FP_ILOGBNAN: Int = -1 - 0x7fffffff

internal val FP_ILOGB0: Int = FP_ILOGBNAN

public fun ilogb(x: Double): Int {
    var i: ULong = x.toRawBits().toULong()
    val e = ((i shr 52) and 0x7ffuL).toInt()
    return if (e == 0) {
        i = i shl 12
        if (i == 0uL) {
            io.github.kotlinmania.libm.math
                .forceEval(
                    0.0 /
                        io.github.kotlinmania.libm.math
                            .zeroF64(),
                )
            return FP_ILOGB0
        }
        // subnormal x
        var e1 = -0x3ff
        while ((i shr 63) == 0uL) {
            e1 -= 1
            i = i shl 1
        }
        e1
    } else if (e == 0x7ff) {
        io.github.kotlinmania.libm.math
            .forceEval(
                0.0 /
                    io.github.kotlinmania.libm.math
                        .zeroF64(),
            )
        if ((i shl 12) != 0uL) {
            FP_ILOGBNAN
        } else {
            Int.MAX_VALUE
        }
    } else {
        e - 0x3ff
    }
}
