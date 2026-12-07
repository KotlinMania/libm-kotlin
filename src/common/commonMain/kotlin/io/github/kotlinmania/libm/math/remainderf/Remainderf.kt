// port-lint: source math/remainderf.rs
package io.github.kotlinmania.libm.math.remainderf

import io.github.kotlinmania.libm.math.remquof.remquof

public fun remainderf(x: Float, y: Float): Float {
    val (result, _) = remquof(x, y)
    return result
}
