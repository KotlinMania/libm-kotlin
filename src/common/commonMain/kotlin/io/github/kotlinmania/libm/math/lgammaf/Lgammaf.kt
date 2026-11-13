// port-lint: source math/lgammaf.rs
package io.github.kotlinmania.libm.math.lgammaf

import io.github.kotlinmania.libm.math.lgammafr.lgammafR

/**
 * The natural logarithm of the
 * [Gamma function](https://en.wikipedia.org/wiki/GammaFunction) (f32).
 */
public fun lgammaf(x: Float): Float = lgammafR(x).value
