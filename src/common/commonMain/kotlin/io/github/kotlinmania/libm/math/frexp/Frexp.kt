// port-lint: source math/frexp.rs
package io.github.kotlinmania.libm.math.frexp

public data class FrexpResult(
    public val significand: Double,
    public val exponent: Int,
)

public fun frexp(x: Double): FrexpResult {
    var y = x.toRawBits().toULong()
    val ee = ((y shr 52) and 0x7ffuL).toInt()
    if (ee == 0) {
        if (x != 0.0) {
            val x1p64 = Double.fromBits(0x43f0000000000000L)
            val (x1, e) = frexp(x * x1p64)
            return FrexpResult(x1, e - 64)
        }
        return FrexpResult(x, 0)
    } else if (ee == 0x7ff) {
        return FrexpResult(x, 0)
    }
    val e1 = ee - 0x3fe
    y = y and 0x800fffffffffffffuL
    y = y or 0x3fe0000000000000uL
    return FrexpResult(Double.fromBits((y).toLong()), e1)
}
