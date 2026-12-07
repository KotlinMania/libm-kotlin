// port-lint: source libm_helper.rs
package io.github.kotlinmania.libm.libmhelper

import io.github.kotlinmania.libm.math.frexp.FrexpResult
import io.github.kotlinmania.libm.math.frexpf.FrexpfResult
import io.github.kotlinmania.libm.math.lgammafr.LgammafResult
import io.github.kotlinmania.libm.math.lgammar.LgammaResult
import io.github.kotlinmania.libm.math.modf.ModfResult
import io.github.kotlinmania.libm.math.modff.ModffResult
import io.github.kotlinmania.libm.math.remquo.RemquoResult
import io.github.kotlinmania.libm.math.remquof.RemquofResult
import io.github.kotlinmania.libm.math.sincos.SincosResult
import io.github.kotlinmania.libm.math.sincosf.SincosfResult
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.libm.math.acos.acos as mathAcos
import io.github.kotlinmania.libm.math.acosf.acosf as mathAcosf
import io.github.kotlinmania.libm.math.acosh.acosh as mathAcosh
import io.github.kotlinmania.libm.math.acoshf.acoshf as mathAcoshf
import io.github.kotlinmania.libm.math.asin.asin as mathAsin
import io.github.kotlinmania.libm.math.asinf.asinf as mathAsinf
import io.github.kotlinmania.libm.math.asinh.asinh as mathAsinh
import io.github.kotlinmania.libm.math.asinhf.asinhf as mathAsinhf
import io.github.kotlinmania.libm.math.atan.atan as mathAtan
import io.github.kotlinmania.libm.math.atan2.atan2 as mathAtan2
import io.github.kotlinmania.libm.math.atan2f.atan2f as mathAtan2f
import io.github.kotlinmania.libm.math.atanf.atanf as mathAtanf
import io.github.kotlinmania.libm.math.atanh.atanh as mathAtanh
import io.github.kotlinmania.libm.math.atanhf.atanhf as mathAtanhf
import io.github.kotlinmania.libm.math.cbrt.cbrt as mathCbrt
import io.github.kotlinmania.libm.math.cbrtf.cbrtf as mathCbrtf
import io.github.kotlinmania.libm.math.ceil.ceil as mathCeil
import io.github.kotlinmania.libm.math.ceil.ceilf as mathCeilf
import io.github.kotlinmania.libm.math.ceil.ceilf128 as mathCeilf128
import io.github.kotlinmania.libm.math.ceil.ceilf16 as mathCeilf16
import io.github.kotlinmania.libm.math.copysign.copysign as mathCopysign
import io.github.kotlinmania.libm.math.copysign.copysignf as mathCopysignf
import io.github.kotlinmania.libm.math.copysign.copysignf128 as mathCopysignf128
import io.github.kotlinmania.libm.math.copysign.copysignf16 as mathCopysignf16
import io.github.kotlinmania.libm.math.cos.cos as mathCos
import io.github.kotlinmania.libm.math.cosf.cosf as mathCosf
import io.github.kotlinmania.libm.math.cosh.cosh as mathCosh
import io.github.kotlinmania.libm.math.coshf.coshf as mathCoshf
import io.github.kotlinmania.libm.math.erf.erf as mathErf
import io.github.kotlinmania.libm.math.erf.erfc as mathErfc
import io.github.kotlinmania.libm.math.erff.erfcf as mathErfcf
import io.github.kotlinmania.libm.math.erff.erff as mathErff
import io.github.kotlinmania.libm.math.exp.exp as mathExp
import io.github.kotlinmania.libm.math.exp10.exp10 as mathExp10
import io.github.kotlinmania.libm.math.exp10f.exp10f as mathExp10f
import io.github.kotlinmania.libm.math.exp2.exp2 as mathExp2
import io.github.kotlinmania.libm.math.exp2f.exp2f as mathExp2f
import io.github.kotlinmania.libm.math.expf.expf as mathExpf
import io.github.kotlinmania.libm.math.expm1.expm1 as mathExpm1
import io.github.kotlinmania.libm.math.expm1f.expm1f as mathExpm1f
import io.github.kotlinmania.libm.math.fabs.fabs as mathFabs
import io.github.kotlinmania.libm.math.fabs.fabsf as mathFabsf
import io.github.kotlinmania.libm.math.fabs.fabsf128 as mathFabsf128
import io.github.kotlinmania.libm.math.fabs.fabsf16 as mathFabsf16
import io.github.kotlinmania.libm.math.fdim.fdim as mathFdim
import io.github.kotlinmania.libm.math.fdim.fdimf as mathFdimf
import io.github.kotlinmania.libm.math.fdim.fdimf128 as mathFdimf128
import io.github.kotlinmania.libm.math.fdim.fdimf16 as mathFdimf16
import io.github.kotlinmania.libm.math.floor.floor as mathFloor
import io.github.kotlinmania.libm.math.floor.floorf as mathFloorf
import io.github.kotlinmania.libm.math.floor.floorf128 as mathFloorf128
import io.github.kotlinmania.libm.math.floor.floorf16 as mathFloorf16
import io.github.kotlinmania.libm.math.fma.fma as mathFma
import io.github.kotlinmania.libm.math.fma.fmaf as mathFmaf
import io.github.kotlinmania.libm.math.fma.fmaf128 as mathFmaf128
import io.github.kotlinmania.libm.math.fminfmax.fmax as mathFmax
import io.github.kotlinmania.libm.math.fminfmax.fmaxf as mathFmaxf
import io.github.kotlinmania.libm.math.fminfmax.fmaxf128 as mathFmaxf128
import io.github.kotlinmania.libm.math.fminfmax.fmaxf16 as mathFmaxf16
import io.github.kotlinmania.libm.math.fminfmax.fmin as mathFmin
import io.github.kotlinmania.libm.math.fminfmax.fminf as mathFminf
import io.github.kotlinmania.libm.math.fminfmax.fminf128 as mathFminf128
import io.github.kotlinmania.libm.math.fminfmax.fminf16 as mathFminf16
import io.github.kotlinmania.libm.math.fminimumfmaximum.fmaximum as mathFmaximum
import io.github.kotlinmania.libm.math.fminimumfmaximum.fmaximumf as mathFmaximumf
import io.github.kotlinmania.libm.math.fminimumfmaximum.fmaximumf128 as mathFmaximumf128
import io.github.kotlinmania.libm.math.fminimumfmaximum.fmaximumf16 as mathFmaximumf16
import io.github.kotlinmania.libm.math.fminimumfmaximum.fminimum as mathFminimum
import io.github.kotlinmania.libm.math.fminimumfmaximum.fminimumf as mathFminimumf
import io.github.kotlinmania.libm.math.fminimumfmaximum.fminimumf128 as mathFminimumf128
import io.github.kotlinmania.libm.math.fminimumfmaximum.fminimumf16 as mathFminimumf16
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fmaximumNum as mathFmaximumNum
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fmaximumNumf as mathFmaximumNumf
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fmaximumNumf128 as mathFmaximumNumf128
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fmaximumNumf16 as mathFmaximumNumf16
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fminimumNum as mathFminimumNum
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fminimumNumf as mathFminimumNumf
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fminimumNumf128 as mathFminimumNumf128
import io.github.kotlinmania.libm.math.fminimumfmaximumnum.fminimumNumf16 as mathFminimumNumf16
import io.github.kotlinmania.libm.math.fmod.fmod as mathFmod
import io.github.kotlinmania.libm.math.fmod.fmodf as mathFmodf
import io.github.kotlinmania.libm.math.fmod.fmodf128 as mathFmodf128
import io.github.kotlinmania.libm.math.fmod.fmodf16 as mathFmodf16
import io.github.kotlinmania.libm.math.frexp.frexp as mathFrexp
import io.github.kotlinmania.libm.math.frexpf.frexpf as mathFrexpf
import io.github.kotlinmania.libm.math.hypot.hypot as mathHypot
import io.github.kotlinmania.libm.math.hypotf.hypotf as mathHypotf
import io.github.kotlinmania.libm.math.ilogb.ilogb as mathIlogb
import io.github.kotlinmania.libm.math.ilogbf.ilogbf as mathIlogbf
import io.github.kotlinmania.libm.math.j0.j0 as mathJ0
import io.github.kotlinmania.libm.math.j0.y0 as mathY0
import io.github.kotlinmania.libm.math.j0f.j0f as mathJ0f
import io.github.kotlinmania.libm.math.j0f.y0f as mathY0f
import io.github.kotlinmania.libm.math.j1.j1 as mathJ1
import io.github.kotlinmania.libm.math.j1.y1 as mathY1
import io.github.kotlinmania.libm.math.j1f.j1f as mathJ1f
import io.github.kotlinmania.libm.math.j1f.y1f as mathY1f
import io.github.kotlinmania.libm.math.jn.jn as mathJn
import io.github.kotlinmania.libm.math.jn.yn as mathYn
import io.github.kotlinmania.libm.math.jnf.jnf as mathJnf
import io.github.kotlinmania.libm.math.jnf.ynf as mathYnf
import io.github.kotlinmania.libm.math.ldexp.ldexp as mathLdexp
import io.github.kotlinmania.libm.math.ldexp.ldexpf as mathLdexpf
import io.github.kotlinmania.libm.math.ldexp.ldexpf128 as mathLdexpf128
import io.github.kotlinmania.libm.math.ldexp.ldexpf16 as mathLdexpf16
import io.github.kotlinmania.libm.math.lgamma.lgamma as mathLgamma
import io.github.kotlinmania.libm.math.lgammaf.lgammaf as mathLgammaf
import io.github.kotlinmania.libm.math.lgammafr.lgammafR as mathLgammafR
import io.github.kotlinmania.libm.math.lgammar.lgammaR as mathLgammaR
import io.github.kotlinmania.libm.math.log.log as mathLog
import io.github.kotlinmania.libm.math.log10.log10 as mathLog10
import io.github.kotlinmania.libm.math.log10f.log10f as mathLog10f
import io.github.kotlinmania.libm.math.log1p.log1p as mathLog1p
import io.github.kotlinmania.libm.math.log1pf.log1pf as mathLog1pf
import io.github.kotlinmania.libm.math.log2.log2 as mathLog2
import io.github.kotlinmania.libm.math.log2f.log2f as mathLog2f
import io.github.kotlinmania.libm.math.logf.logf as mathLogf
import io.github.kotlinmania.libm.math.modf.modf as mathModf
import io.github.kotlinmania.libm.math.modff.modff as mathModff
import io.github.kotlinmania.libm.math.nextafter.nextafter as mathNextafter
import io.github.kotlinmania.libm.math.nextafterf.nextafterf as mathNextafterf
import io.github.kotlinmania.libm.math.pow.pow as mathPow
import io.github.kotlinmania.libm.math.powf.powf as mathPowf
import io.github.kotlinmania.libm.math.remainder.remainder as mathRemainder
import io.github.kotlinmania.libm.math.remainderf.remainderf as mathRemainderf
import io.github.kotlinmania.libm.math.remquo.remquo as mathRemquo
import io.github.kotlinmania.libm.math.remquof.remquof as mathRemquof
import io.github.kotlinmania.libm.math.rint.rint as mathRint
import io.github.kotlinmania.libm.math.rint.rintf as mathRintf
import io.github.kotlinmania.libm.math.rint.rintf128 as mathRintf128
import io.github.kotlinmania.libm.math.rint.rintf16 as mathRintf16
import io.github.kotlinmania.libm.math.round.round as mathRound
import io.github.kotlinmania.libm.math.round.roundf as mathRoundf
import io.github.kotlinmania.libm.math.round.roundf128 as mathRoundf128
import io.github.kotlinmania.libm.math.round.roundf16 as mathRoundf16
import io.github.kotlinmania.libm.math.roundeven.roundeven as mathRoundeven
import io.github.kotlinmania.libm.math.roundeven.roundevenf as mathRoundevenf
import io.github.kotlinmania.libm.math.roundeven.roundevenf128 as mathRoundevenf128
import io.github.kotlinmania.libm.math.roundeven.roundevenf16 as mathRoundevenf16
import io.github.kotlinmania.libm.math.scalbn.scalbn as mathScalbn
import io.github.kotlinmania.libm.math.scalbn.scalbnf as mathScalbnf
import io.github.kotlinmania.libm.math.scalbn.scalbnf128 as mathScalbnf128
import io.github.kotlinmania.libm.math.scalbn.scalbnf16 as mathScalbnf16
import io.github.kotlinmania.libm.math.sin.sin as mathSin
import io.github.kotlinmania.libm.math.sincos.sincos as mathSincos
import io.github.kotlinmania.libm.math.sincosf.sincosf as mathSincosf
import io.github.kotlinmania.libm.math.sinf.sinf as mathSinf
import io.github.kotlinmania.libm.math.sinh.sinh as mathSinh
import io.github.kotlinmania.libm.math.sinhf.sinhf as mathSinhf
import io.github.kotlinmania.libm.math.sqrt.sqrt as mathSqrt
import io.github.kotlinmania.libm.math.sqrt.sqrtf as mathSqrtf
import io.github.kotlinmania.libm.math.sqrt.sqrtf128 as mathSqrtf128
import io.github.kotlinmania.libm.math.sqrt.sqrtf16 as mathSqrtf16
import io.github.kotlinmania.libm.math.tan.tan as mathTan
import io.github.kotlinmania.libm.math.tanf.tanf as mathTanf
import io.github.kotlinmania.libm.math.tanh.tanh as mathTanh
import io.github.kotlinmania.libm.math.tanhf.tanhf as mathTanhf
import io.github.kotlinmania.libm.math.tgamma.tgamma as mathTgamma
import io.github.kotlinmania.libm.math.tgammaf.tgammaf as mathTgammaf
import io.github.kotlinmania.libm.math.trunc.trunc as mathTrunc
import io.github.kotlinmania.libm.math.trunc.truncf as mathTruncf
import io.github.kotlinmania.libm.math.trunc.truncf128 as mathTruncf128
import io.github.kotlinmania.libm.math.trunc.truncf16 as mathTruncf16

/**
 * Overloaded helper object for `libm` functions across [Float], [Double], [F16], and [F128].
 *
 * ```kotlin
 * import io.github.kotlinmania.libm.libmhelper.Libm
 * import io.github.kotlinmania.libm.math.cos.cos
 * import io.github.kotlinmania.libm.math.cosf.cosf
 * import io.github.kotlinmania.libm.math.sin.sin
 * import io.github.kotlinmania.libm.math.sinf.sinf
 *
 * val piF32 = 3.1415927f
 * val piF64 = 3.141592653589793
 *
 * check(Libm.cos(0.0f) == cosf(0.0f))
 * check(Libm.sin(piF32) == sinf(piF32))
 *
 * check(Libm.cos(0.0) == cos(0.0))
 * check(Libm.sin(piF64) == sin(piF64))
 * ```
 */
public object Libm {
    // f32 overloads
    public fun acos(x: Float): Float = mathAcosf(x)
    public fun acosh(x: Float): Float = mathAcoshf(x)
    public fun asin(x: Float): Float = mathAsinf(x)
    public fun asinh(x: Float): Float = mathAsinhf(x)
    public fun atan(x: Float): Float = mathAtanf(x)
    public fun atan2(y: Float, x: Float): Float = mathAtan2f(y, x)
    public fun atanh(x: Float): Float = mathAtanhf(x)
    public fun cbrt(x: Float): Float = mathCbrtf(x)
    public fun ceil(x: Float): Float = mathCeilf(x)
    public fun copysign(x: Float, y: Float): Float = mathCopysignf(x, y)
    public fun cos(x: Float): Float = mathCosf(x)
    public fun cosh(x: Float): Float = mathCoshf(x)
    public fun erf(x: Float): Float = mathErff(x)
    public fun erfc(x: Float): Float = mathErfcf(x)
    public fun exp(x: Float): Float = mathExpf(x)
    public fun exp10(x: Float): Float = mathExp10f(x)
    public fun exp2(x: Float): Float = mathExp2f(x)
    public fun expm1(x: Float): Float = mathExpm1f(x)
    public fun fabs(x: Float): Float = mathFabsf(x)
    public fun fdim(x: Float, y: Float): Float = mathFdimf(x, y)
    public fun floor(x: Float): Float = mathFloorf(x)
    public fun fma(x: Float, y: Float, z: Float): Float = mathFmaf(x, y, z)
    public fun fmax(x: Float, y: Float): Float = mathFmaxf(x, y)
    public fun fmaximum(x: Float, y: Float): Float = mathFmaximumf(x, y)
    public fun fmaximumNum(x: Float, y: Float): Float = mathFmaximumNumf(x, y)
    public fun fmaximumNumf(x: Float, y: Float): Float = mathFmaximumNumf(x, y)
    public fun fmaximumf(x: Float, y: Float): Float = mathFmaximumf(x, y)
    public fun fmin(x: Float, y: Float): Float = mathFminf(x, y)
    public fun fminimum(x: Float, y: Float): Float = mathFminimumf(x, y)
    public fun fminimumNum(x: Float, y: Float): Float = mathFminimumNumf(x, y)
    public fun fminimumNumf(x: Float, y: Float): Float = mathFminimumNumf(x, y)
    public fun fminimumf(x: Float, y: Float): Float = mathFminimumf(x, y)
    public fun fmod(x: Float, y: Float): Float = mathFmodf(x, y)
    public fun frexp(x: Float): FrexpfResult = mathFrexpf(x)
    public fun hypot(x: Float, y: Float): Float = mathHypotf(x, y)
    public fun ilogb(x: Float): Int = mathIlogbf(x)
    public fun j0(x: Float): Float = mathJ0f(x)
    public fun j1(x: Float): Float = mathJ1f(x)
    public fun jn(n: Int, x: Float): Float = mathJnf(n, x)
    public fun ldexp(x: Float, n: Int): Float = mathLdexpf(x, n)
    public fun lgamma(x: Float): Float = mathLgammaf(x)
    public fun lgammaR(x: Float): LgammafResult = mathLgammafR(x)
    public fun log(x: Float): Float = mathLogf(x)
    public fun log10(x: Float): Float = mathLog10f(x)
    public fun log1p(x: Float): Float = mathLog1pf(x)
    public fun log2(x: Float): Float = mathLog2f(x)
    public fun modf(x: Float): ModffResult = mathModff(x)
    public fun nextafter(x: Float, y: Float): Float = mathNextafterf(x, y)
    public fun pow(x: Float, y: Float): Float = mathPowf(x, y)
    public fun remainder(x: Float, y: Float): Float = mathRemainderf(x, y)
    public fun remquo(x: Float, y: Float): RemquofResult = mathRemquof(x, y)
    public fun rint(x: Float): Float = mathRintf(x)
    public fun round(x: Float): Float = mathRoundf(x)
    public fun roundeven(x: Float): Float = mathRoundevenf(x)
    public fun scalbn(x: Float, n: Int): Float = mathScalbnf(x, n)
    public fun sin(x: Float): Float = mathSinf(x)
    public fun sincos(x: Float): SincosfResult = mathSincosf(x)
    public fun sinh(x: Float): Float = mathSinhf(x)
    public fun sqrt(x: Float): Float = mathSqrtf(x)
    public fun tan(x: Float): Float = mathTanf(x)
    public fun tanh(x: Float): Float = mathTanhf(x)
    public fun tgamma(x: Float): Float = mathTgammaf(x)
    public fun trunc(x: Float): Float = mathTruncf(x)
    public fun y0(x: Float): Float = mathY0f(x)
    public fun y1(x: Float): Float = mathY1f(x)
    public fun yn(n: Int, x: Float): Float = mathYnf(n, x)

    // f64 overloads
    public fun acos(x: Double): Double = mathAcos(x)
    public fun acosh(x: Double): Double = mathAcosh(x)
    public fun asin(x: Double): Double = mathAsin(x)
    public fun asinh(x: Double): Double = mathAsinh(x)
    public fun atan(x: Double): Double = mathAtan(x)
    public fun atan2(y: Double, x: Double): Double = mathAtan2(y, x)
    public fun atanh(x: Double): Double = mathAtanh(x)
    public fun cbrt(x: Double): Double = mathCbrt(x)
    public fun ceil(x: Double): Double = mathCeil(x)
    public fun copysign(x: Double, y: Double): Double = mathCopysign(x, y)
    public fun cos(x: Double): Double = mathCos(x)
    public fun cosh(x: Double): Double = mathCosh(x)
    public fun erf(x: Double): Double = mathErf(x)
    public fun erfc(x: Double): Double = mathErfc(x)
    public fun exp(x: Double): Double = mathExp(x)
    public fun exp10(x: Double): Double = mathExp10(x)
    public fun exp2(x: Double): Double = mathExp2(x)
    public fun expm1(x: Double): Double = mathExpm1(x)
    public fun fabs(x: Double): Double = mathFabs(x)
    public fun fdim(x: Double, y: Double): Double = mathFdim(x, y)
    public fun floor(x: Double): Double = mathFloor(x)
    public fun fma(x: Double, y: Double, z: Double): Double = mathFma(x, y, z)
    public fun fmax(x: Double, y: Double): Double = mathFmax(x, y)
    public fun fmaximum(x: Double, y: Double): Double = mathFmaximum(x, y)
    public fun fmaximumNum(x: Double, y: Double): Double = mathFmaximumNum(x, y)
    public fun fmin(x: Double, y: Double): Double = mathFmin(x, y)
    public fun fminimum(x: Double, y: Double): Double = mathFminimum(x, y)
    public fun fminimumNum(x: Double, y: Double): Double = mathFminimumNum(x, y)
    public fun fmod(x: Double, y: Double): Double = mathFmod(x, y)
    public fun frexp(x: Double): FrexpResult = mathFrexp(x)
    public fun hypot(x: Double, y: Double): Double = mathHypot(x, y)
    public fun ilogb(x: Double): Int = mathIlogb(x)
    public fun j0(x: Double): Double = mathJ0(x)
    public fun j1(x: Double): Double = mathJ1(x)
    public fun jn(n: Int, x: Double): Double = mathJn(n, x)
    public fun ldexp(x: Double, n: Int): Double = mathLdexp(x, n)
    public fun lgamma(x: Double): Double = mathLgamma(x)
    public fun lgammaR(x: Double): LgammaResult = mathLgammaR(x)
    public fun log(x: Double): Double = mathLog(x)
    public fun log10(x: Double): Double = mathLog10(x)
    public fun log1p(x: Double): Double = mathLog1p(x)
    public fun log2(x: Double): Double = mathLog2(x)
    public fun modf(x: Double): ModfResult = mathModf(x)
    public fun nextafter(x: Double, y: Double): Double = mathNextafter(x, y)
    public fun pow(x: Double, y: Double): Double = mathPow(x, y)
    public fun remainder(x: Double, y: Double): Double = mathRemainder(x, y)
    public fun remquo(x: Double, y: Double): RemquoResult = mathRemquo(x, y)
    public fun rint(x: Double): Double = mathRint(x)
    public fun round(x: Double): Double = mathRound(x)
    public fun roundevem(x: Double): Double = mathRoundeven(x)
    public fun roundeven(x: Double): Double = mathRoundeven(x)
    public fun scalbn(x: Double, n: Int): Double = mathScalbn(x, n)
    public fun sin(x: Double): Double = mathSin(x)
    public fun sincos(x: Double): SincosResult = mathSincos(x)
    public fun sinh(x: Double): Double = mathSinh(x)
    public fun sqrt(x: Double): Double = mathSqrt(x)
    public fun tan(x: Double): Double = mathTan(x)
    public fun tanh(x: Double): Double = mathTanh(x)
    public fun tgamma(x: Double): Double = mathTgamma(x)
    public fun trunc(x: Double): Double = mathTrunc(x)
    public fun y0(x: Double): Double = mathY0(x)
    public fun y1(x: Double): Double = mathY1(x)
    public fun yn(n: Int, x: Double): Double = mathYn(n, x)

    // f16 overloads
    public fun ceil(x: F16): F16 = mathCeilf16(x)
    public fun copysign(x: F16, y: F16): F16 = mathCopysignf16(x, y)
    public fun fabs(x: F16): F16 = mathFabsf16(x)
    public fun fdim(x: F16, y: F16): F16 = mathFdimf16(x, y)
    public fun floor(x: F16): F16 = mathFloorf16(x)
    public fun fmax(x: F16, y: F16): F16 = mathFmaxf16(x, y)
    public fun fmaximum(x: F16, y: F16): F16 = mathFmaximumf16(x, y)
    public fun fmaximumNum(x: F16, y: F16): F16 = mathFmaximumNumf16(x, y)
    public fun fmaximumf16(x: F16, y: F16): F16 = mathFmaximumf16(x, y)
    public fun fmin(x: F16, y: F16): F16 = mathFminf16(x, y)
    public fun fminimum(x: F16, y: F16): F16 = mathFminimumf16(x, y)
    public fun fminimumNum(x: F16, y: F16): F16 = mathFminimumNumf16(x, y)
    public fun fmod(x: F16, y: F16): F16 = mathFmodf16(x, y)
    public fun ldexp(x: F16, n: Int): F16 = mathLdexpf16(x, n)
    public fun rint(x: F16): F16 = mathRintf16(x)
    public fun round(x: F16): F16 = mathRoundf16(x)
    public fun roundeven(x: F16): F16 = mathRoundevenf16(x)
    public fun scalbn(x: F16, n: Int): F16 = mathScalbnf16(x, n)
    public fun sqrt(x: F16): F16 = mathSqrtf16(x)
    public fun sqrtf(x: F16): F16 = mathSqrtf16(x)
    public fun trunc(x: F16): F16 = mathTruncf16(x)
    public fun truncf(x: F16): F16 = mathTruncf16(x)

    // f128 overloads
    public fun ceil(x: F128): F128 = mathCeilf128(x)
    public fun copysign(x: F128, y: F128): F128 = mathCopysignf128(x, y)
    public fun fabs(x: F128): F128 = mathFabsf128(x)
    public fun fdim(x: F128, y: F128): F128 = mathFdimf128(x, y)
    public fun floor(x: F128): F128 = mathFloorf128(x)
    public fun fma(x: F128, y: F128, z: F128): F128 = mathFmaf128(x, y, z)
    public fun fmax(x: F128, y: F128): F128 = mathFmaxf128(x, y)
    public fun fmaximum(x: F128, y: F128): F128 = mathFmaximumf128(x, y)
    public fun fmaximumNum(x: F128, y: F128): F128 = mathFmaximumNumf128(x, y)
    public fun fmin(x: F128, y: F128): F128 = mathFminf128(x, y)
    public fun fminimum(x: F128, y: F128): F128 = mathFminimumf128(x, y)
    public fun fminimumNum(x: F128, y: F128): F128 = mathFminimumNumf128(x, y)
    public fun fmod(x: F128, y: F128): F128 = mathFmodf128(x, y)
    public fun ldexp(x: F128, n: Int): F128 = mathLdexpf128(x, n)
    public fun rint(x: F128): F128 = mathRintf128(x)
    public fun round(x: F128): F128 = mathRoundf128(x)
    public fun roundeven(x: F128): F128 = mathRoundevenf128(x)
    public fun scalbn(x: F128, n: Int): F128 = mathScalbnf128(x, n)
    public fun sqrt(x: F128): F128 = mathSqrtf128(x)
    public fun trunc(x: F128): F128 = mathTruncf128(x)
}
