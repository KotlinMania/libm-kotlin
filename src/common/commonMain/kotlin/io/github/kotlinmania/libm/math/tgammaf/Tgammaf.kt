// port-lint: source math/tgammaf.rs
package io.github.kotlinmania.libm.math.tgammaf

import io.github.kotlinmania.libm.math.support.floattraits.f32Round
import io.github.kotlinmania.libm.math.tgamma.tgamma

/**
 * The [Gamma function](https://en.wikipedia.org/wiki/GammaFunction) (f32).
 */
public fun tgammaf(x: Float): Float = f32Round(tgamma(x.toDouble()).toFloat())
