// port-lint: source math/expo2.rs
package io.github.kotlinmania.libm.math.expo2

import io.github.kotlinmania.libm.math.combineWords
import io.github.kotlinmania.libm.math.exp.exp
import io.github.kotlinmania.libm.math.kexpo2.K

// exp(x)/2 for x >= log(DBL_MAX), slightly better than 0.5*exp(x/2)*exp(x/2)
internal fun expo2(x: Double): Double {
    // k is such that k*ln2 has minimal relative error and x - kln2 > log(DBL_MIN)
    val K: Int = 2043
    val kln2 = Double.fromBits(0x40962066151add8bL)
    // note that k is odd and scale*scale overflows
    val scale = combineWords(((0x3ff + K / 2).toUInt()) shl 20, 0u)
    // exp(x - k ln2) * 2**(k-1)
    return exp(x - kln2) * scale * scale
}
