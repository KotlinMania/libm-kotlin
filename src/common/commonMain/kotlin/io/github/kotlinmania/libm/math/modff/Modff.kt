// port-lint: source math/modff.rs
package io.github.kotlinmania.libm.math.modff

public data class ModffResult(
    public val fractional: Float,
    public val integral: Float,
)

public fun modff(x: Float): ModffResult {
    val rv2: Float
    var u: UInt = x.toRawBits().toUInt()
    val mask: UInt
    val e = (((u shr 23) and 0xffu).toInt()) - 0x7f
    // no fractional part
    if (e >= 23) {
        rv2 = x
        if (e == 0x80 && (u shl 9) != 0u) {
            // nan
            return ModffResult(x, rv2)
        }
        u = u and 0x80000000u
        return ModffResult(Float.fromBits((u).toInt()), rv2)
    }
    // no integral part
    if (e < 0) {
        u = u and 0x80000000u
        rv2 = Float.fromBits((u).toInt())
        return ModffResult(x, rv2)
    }
    mask = 0x007fffffu shr e
    if ((u and mask) == 0u) {
        rv2 = x
        u = u and 0x80000000u
        return ModffResult(Float.fromBits((u).toInt()), rv2)
    }
    u = u and mask.inv()
    rv2 = Float.fromBits((u).toInt())
    return ModffResult(x - rv2, rv2)
}
