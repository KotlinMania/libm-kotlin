// port-lint: source math/frexpf.rs
package io.github.kotlinmania.libm.math.frexpf

public data class FrexpfResult(
    public val significand: Float,
    public val exponent: Int,
)

public fun frexpf(x: Float): FrexpfResult {
    var y = x.toRawBits().toUInt()
    val ee: Int = ((y shr 23) and 0xffu).toInt()
    if (ee == 0) {
        if (x != 0.0f) {
            val x1p64 = Float.fromBits(0x5f800000)
            val (x1, e) = frexpf(x * x1p64)
            return FrexpfResult(x1, e - 64)
        } else {
            return FrexpfResult(x, 0)
        }
    } else if (ee == 0xff) {
        return FrexpfResult(x, 0)
    }
    val e1 = ee - 0x7e
    y = y and 0x807fffffu
    y = y or 0x3f000000u
    return FrexpfResult(Float.fromBits((y).toInt()), e1)
}
