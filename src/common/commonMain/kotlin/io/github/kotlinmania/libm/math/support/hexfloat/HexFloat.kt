// port-lint: source math/support/hex_float.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.hexfloat

import io.github.kotlinmania.libm.math.support.big.U128Spec
import io.github.kotlinmania.libm.math.support.env.Round
import io.github.kotlinmania.libm.math.support.env.Status
import io.github.kotlinmania.libm.math.support.floattraits.F128Spec
import io.github.kotlinmania.libm.math.support.floattraits.F16Spec
import io.github.kotlinmania.libm.math.support.floattraits.F32Spec
import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import io.github.kotlinmania.libm.math.support.floattraits.FloatSpec
import io.github.kotlinmania.libm.math.support.floattraits.f128FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f32FromBits
import io.github.kotlinmania.libm.math.support.floattraits.f64FromBits
import io.github.kotlinmania.rustlang.core.F128
import io.github.kotlinmania.rustlang.core.F16
import io.github.kotlinmania.rustlang.core.U128

/** Construct a 16-bit float from hex float representation (C-style). */
internal fun hf16(s: String): F16 {
    val outcome = parseHexExact(s, 16u, 10u)
    if (outcome.error != null) error(outcome.error.message)
    return F16.fromBits(outcome.bits.toUShort())
}

/** Construct a 32-bit float from hex float representation (C-style). */
internal fun hf32(s: String): Float {
    val outcome = parseHexExact(s, 32u, 23u)
    if (outcome.error != null) error(outcome.error.message)
    return f32FromBits(outcome.bits.toUInt())
}

/** Construct a 64-bit float from hex float representation (C-style). */
internal fun hf64(s: String): Double {
    val outcome = parseHexExact(s, 64u, 52u)
    if (outcome.error != null) error(outcome.error.message)
    return f64FromBits(outcome.bits.toULong())
}

/** Construct a 128-bit float from hex float representation (C-style). */
internal fun hf128(s: String): F128 {
    val outcome = parseHexExact(s, 128u, 112u)
    if (outcome.error != null) error(outcome.error.message)
    return f128FromBits(outcome.bits)
}

internal data class HexFloatParseError(
    internal val message: String,
)

internal class HexExactOutcome private constructor(
    internal val bits: U128,
    internal val error: HexFloatParseError?,
) {
    internal companion object {
        internal fun ok(bits: U128): HexExactOutcome = HexExactOutcome(bits, null)

        internal fun err(message: String): HexExactOutcome = HexExactOutcome(U128.ZERO, HexFloatParseError(message))

        internal fun err(e: HexFloatParseError): HexExactOutcome = HexExactOutcome(U128.ZERO, e)
    }
}

internal class HexAnyOutcome private constructor(
    internal val bits: U128,
    internal val status: Status,
    internal val error: HexFloatParseError?,
) {
    internal companion object {
        internal fun ok(
            bits: U128,
            status: Status,
        ): HexAnyOutcome = HexAnyOutcome(bits, status, null)

        internal fun err(message: String): HexAnyOutcome =
            HexAnyOutcome(U128.ZERO, Status.OK, HexFloatParseError(message))

        internal fun err(e: HexFloatParseError): HexAnyOutcome = HexAnyOutcome(U128.ZERO, Status.OK, e)
    }
}

/**
 * Parses any float to its bitwise representation, returning an error if it cannot be represented exactly.
 */
internal fun parseHexExact(
    s: String,
    bits: UInt,
    sigBits: UInt,
): HexExactOutcome {
    val res = parseAny(s, bits, sigBits, Round.Nearest)
    if (res.error != null) return HexExactOutcome.err(res.error)
    return when {
        res.status == Status.OK -> HexExactOutcome.ok(res.bits)
        res.status.overflow() -> HexExactOutcome.err("the value is too huge")
        res.status.underflow() -> HexExactOutcome.err("the value is too tiny")
        res.status.inexact() -> HexExactOutcome.err("the value is too precise")
        else -> error("unreachable hex float status: ${res.status}")
    }
}

private fun shlU128Unbounded(
    x: U128,
    n: Int,
): U128 = if (n < 0 || n >= 128) U128.ZERO else x shl n

private fun shrU128Unbounded(
    x: U128,
    n: Int,
): U128 = if (n < 0 || n >= 128) U128.ZERO else x shr n

private fun trailingZerosU128(x: U128): UInt =
    if (x.low != 0uL) {
        x.low.countTrailingZeroBits().toUInt()
    } else if (x.high != 0uL) {
        64u + x.high.countTrailingZeroBits().toUInt()
    } else {
        128u
    }

/**
 * Parse any float from hex to its bitwise representation.
 */
internal fun parseAny(
    s: String,
    bits: UInt,
    sigBits: UInt,
    round: Round,
): HexAnyOutcome {
    val bytes = s.encodeToByteArray()
    var idx = 0

    if (sigBits > 119u || bits > 128u || bits < sigBits + 3u || bits > sigBits + 30u) {
        return HexAnyOutcome.err("unsupported target float configuration")
    }

    val neg = idx < bytes.size && bytes[idx] == '-'.code.toByte()
    if (idx < bytes.size && (bytes[idx] == '-'.code.toByte() || bytes[idx] == '+'.code.toByte())) {
        idx += 1
    }

    val signBit = shlU128Unbounded(U128.ONE, (bits - 1u).toInt())
    val quietBit = shlU128Unbounded(U128.ONE, (sigBits - 1u).toInt())
    val nan = signBit - quietBit
    val inf = nan - quietBit

    val remLen = bytes.size - idx
    var x: U128
    val status: Status
    if (remLen == 3 &&
        (bytes[idx] == 'i'.code.toByte() || bytes[idx] == 'I'.code.toByte()) &&
        (bytes[idx + 1] == 'n'.code.toByte() || bytes[idx + 1] == 'N'.code.toByte()) &&
        (bytes[idx + 2] == 'f'.code.toByte() || bytes[idx + 2] == 'F'.code.toByte())
    ) {
        x = inf
        status = Status.OK
    } else if (remLen == 3 &&
        (bytes[idx] == 'n'.code.toByte() || bytes[idx] == 'N'.code.toByte()) &&
        (bytes[idx + 1] == 'a'.code.toByte() || bytes[idx + 1] == 'A'.code.toByte()) &&
        (bytes[idx + 2] == 'n'.code.toByte() || bytes[idx + 2] == 'N'.code.toByte())
    ) {
        x = nan
        status = Status.OK
    } else if (remLen >= 2 &&
        bytes[idx] == '0'.code.toByte() &&
        (bytes[idx + 1] == 'x'.code.toByte() || bytes[idx + 1] == 'X'.code.toByte())
    ) {
        val effRound =
            if (neg) {
                when (round) {
                    Round.Positive -> Round.Negative
                    Round.Negative -> Round.Positive
                    Round.Nearest, Round.Zero -> round
                }
            } else {
                round
            }
        val finite = parseFinite(bytes, idx + 2, bits, sigBits, effRound)
        if (finite.error != null) return finite
        x = finite.bits
        status = finite.status
    } else {
        return HexAnyOutcome.err("no hex indicator")
    }

    if (neg) {
        x = x xor signBit
    }

    return HexAnyOutcome.ok(x, status)
}

private fun parseFinite(
    bytes: ByteArray,
    startIdx: Int,
    bits: UInt,
    sigBits: UInt,
    roundingMode: Round,
): HexAnyOutcome {
    val expBits: UInt = bits - sigBits - 1u
    val maxMsb: Int = (1 shl (expBits - 1u).toInt()) - 1
    val minLsb: Int = 1 - maxMsb - sigBits.toInt()

    val parsed = parseHex(bytes, startIdx)
    if (parsed.error != null) return HexAnyOutcome.err(parsed.error)
    if (parsed.sig == U128.ZERO) return HexAnyOutcome.ok(U128.ZERO, Status.OK)

    var sig = parsed.sig
    var exp = parsed.exp

    var roundBits = u128Ilog2(sig).toInt() - sigBits.toInt()
    if (exp < minLsb - roundBits) {
        roundBits = minLsb - exp
    }

    var status = Status.OK
    exp += roundBits

    if (roundBits > 0) {
        if (roundBits == 1) {
            sig = sig shl 1
        } else if (roundBits > 2) {
            sig = shrOddRounding(sig, (roundBits - 2).toUInt())
        }

        if ((sig.low and 3uL) != 0uL) {
            status = Status.INEXACT
        }

        sig = shr2Round(sig, roundingMode)
    } else if (roundBits < 0) {
        sig = shlU128Unbounded(sig, -roundBits)
    }

    val uexpRaw = U128.fromLong((exp - minLsb).toLong())
    val uexp = shlU128Unbounded(uexpRaw, sigBits.toInt())
    val inf = shlU128Unbounded(shlU128Unbounded(U128.ONE, expBits.toInt()) - U128.ONE, sigBits.toInt())

    val checked = U128Spec.checkedAdd(sig, uexp)
    val resultBits =
        if (checked != null && checked < inf) {
            if (status.inexact() && checked < shlU128Unbounded(U128.ONE, sigBits.toInt())) {
                status = status.with(Status.UNDERFLOW)
            }
            checked
        } else {
            status = status.with(Status.OVERFLOW).with(Status.INEXACT)
            when (roundingMode) {
                Round.Positive, Round.Nearest -> inf
                Round.Negative, Round.Zero -> inf - U128.ONE
            }
        }
    return HexAnyOutcome.ok(resultBits, status)
}

private fun shrOddRounding(
    x: U128,
    k: UInt,
): U128 =
    if (k < 128u) {
        val inexact = trailingZerosU128(x) < k
        shrU128Unbounded(x, k.toInt()) or (if (inexact) U128.ONE else U128.ZERO)
    } else {
        if (x != U128.ZERO) U128.ONE else U128.ZERO
    }

private fun shr2Round(
    xIn: U128,
    round: Round,
): U128 {
    val t = (xIn.low.toUInt() and 7u).toInt()
    val x = xIn shr 2
    return when (round) {
        Round.Nearest -> {
            val inc = ((0xC8 ushr t) and 1)
            if (inc != 0) x + U128.ONE else x
        }
        Round.Negative, Round.Zero -> x
        Round.Positive -> if ((t and 3) != 0) x + U128.ONE else x
    }
}

private class Parsed(
    val sig: U128,
    val exp: Int,
    val error: HexFloatParseError?,
)

private fun parseHex(
    bytes: ByteArray,
    startIdx: Int,
): Parsed {
    var idx = startIdx
    var sig = U128.ZERO
    var exp = 0

    var seenPoint = false
    var someDigits = false
    var inexact = false

    while (idx < bytes.size) {
        val c = bytes[idx].toInt() and 0xFF
        idx += 1
        when (c) {
            '.'.code -> {
                if (seenPoint) {
                    return Parsed(U128.ZERO, 0, HexFloatParseError("unexpected '.' parsing fractional digits"))
                }
                seenPoint = true
            }
            'p'.code, 'P'.code -> break
            else -> {
                val digit =
                    hexDigit(c)
                        ?: return Parsed(U128.ZERO, 0, HexFloatParseError("expected hexadecimal digit"))
                someDigits = true
                if ((sig shr 124) == U128.ZERO) {
                    sig = (sig shl 4) or U128.fromInt(digit)
                } else {
                    exp += 4
                    inexact = inexact || (digit != 0)
                }
                if (seenPoint) {
                    exp -= 4
                }
            }
        }
    }
    if (inexact) {
        sig = sig or U128.ONE
    }
    if (!someDigits) {
        return Parsed(U128.ZERO, 0, HexFloatParseError("at least one digit is required"))
    }

    someDigits = false
    val negateExp = idx < bytes.size && bytes[idx] == '-'.code.toByte()
    if (idx < bytes.size && (bytes[idx] == '-'.code.toByte() || bytes[idx] == '+'.code.toByte())) {
        idx += 1
    }

    var pexp = 0u
    while (idx < bytes.size) {
        val c = bytes[idx].toInt() and 0xFF
        idx += 1
        val digit =
            decDigit(c)
                ?: return Parsed(U128.ZERO, 0, HexFloatParseError("expected decimal digit"))
        someDigits = true
        val mul10 = pexp.toULong() * 10uL
        val sum = (if (mul10 > UInt.MAX_VALUE.toULong()) UInt.MAX_VALUE.toULong() else mul10) + digit.toULong()
        pexp = if (sum > UInt.MAX_VALUE.toULong()) UInt.MAX_VALUE else sum.toUInt()
    }
    if (!someDigits) {
        return Parsed(U128.ZERO, 0, HexFloatParseError("at least one exponent digit is required"))
    }

    val e = if (negateExp) exp.toLong() - pexp.toLong() else exp.toLong() + pexp.toLong()
    exp =
        when {
            e < Int.MIN_VALUE.toLong() -> Int.MIN_VALUE
            e > Int.MAX_VALUE.toLong() -> Int.MAX_VALUE
            else -> e.toInt()
        }
    return Parsed(sig, exp, null)
}

private fun decDigit(c: Int): Int? = if (c in '0'.code..'9'.code) c - '0'.code else null

private fun hexDigit(c: Int): Int? =
    when (c) {
        in '0'.code..'9'.code -> c - '0'.code
        in 'a'.code..'f'.code -> c - 'a'.code + 10
        in 'A'.code..'F'.code -> c - 'A'.code + 10
        else -> null
    }

private fun u128Ilog2(v: U128): UInt {
    check(v != U128.ZERO) { "u128Ilog2 of zero" }
    return 127u - U128Spec.leadingZeros(v)
}

/**
 * Format a floating point value as its IEEE hex (`%a`) representation.
 */
internal fun <F, OS, U, D> fmtAnyHex(
    x: F,
    spec: FloatSpec<F, OS, U, D>,
): String {
    val sb = StringBuilder()
    if (spec.isSignNegative(x)) {
        sb.append('-')
    }
    if (spec.isNan(x)) {
        sb.append("NaN")
        return sb.toString()
    }
    if (spec.isInfinite(x)) {
        sb.append("inf")
        return sb.toString()
    }
    if (spec.ieeeEq(x, spec.zero)) {
        sb.append("0x0p+0")
        return sb.toString()
    }

    var exponent = spec.expUnbiased(x)
    val sig = spec.intSpec.bitAnd(spec.toBits(x), spec.sigMask)
    val bias = spec.expBias.toInt()
    val mshift = (4u - (spec.sigBits % 4u)) % 4u
    val shiftedSig = spec.intSpec.shlU32(sig, mshift)
    val mwidth = ((spec.sigBits.toInt() + 3) / 4)
    val leading =
        if (exponent == -bias) {
            exponent += 1
            "0."
        } else {
            "1."
        }
    sb.append("0x")
    sb.append(leading)
    for (nibIdx in (mwidth - 1) downTo 0) {
        val nib = spec.intSpec.toU32Lossy(spec.intSpec.shrU32(shiftedSig, (nibIdx * 4).toUInt())) and 0xFu
        sb.append("0123456789abcdef"[nib.toInt()])
    }
    sb.append('p')
    if (exponent >= 0) sb.append('+')
    sb.append(exponent)
    return sb.toString()
}

internal fun hexf16(x: F16): String = fmtAnyHex(x, F16Spec)

internal fun hexf32(x: Float): String = fmtAnyHex(x, F32Spec)

internal fun hexf64(x: Double): String = fmtAnyHex(x, F64Spec)

internal fun hexf128(x: F128): String = fmtAnyHex(x, F128Spec)
