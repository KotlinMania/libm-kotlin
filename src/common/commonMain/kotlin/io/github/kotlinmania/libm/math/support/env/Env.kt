// port-lint: source math/support/env.rs
package io.github.kotlinmania.libm.math.support.env

/**
 * A value combined with a floating point status.
 */
internal class FpResult<T>(
    internal val value: T,
    internal val status: Status,
) {
    internal operator fun component1(): T = value

    internal operator fun component2(): Status = status

    internal companion object {
        internal fun <T> new(
            value: T,
            status: Status,
        ): FpResult<T> = FpResult(value, status)

        /**
         * Return `value` with `Status.OK`.
         */
        internal fun <T> ok(value: T): FpResult<T> = FpResult(value, Status.OK)
    }
}

/**
 * IEEE 754 rounding mode, excluding the optional `roundTiesToAway` version of nearest.
 *
 * Integer representation comes from what CORE-MATH uses for indexing.
 */
internal enum class Round(
    internal val rawValue: Int,
) {
    /** IEEE 754 nearest, `roundTiesToEven`. */
    Nearest(0),

    /** IEEE 754 `roundTowardNegative`. */
    Negative(1),

    /** IEEE 754 `roundTowardPositive`. */
    Positive(2),

    /** IEEE 754 `roundTowardZero`. */
    Zero(3),
}

/**
 * IEEE 754 exception status flags.
 */
internal data class Status(
    internal val bits: UByte,
) {
    /** True if `UNDERFLOW` is set. */
    internal fun underflow(): Boolean = (bits.toInt() and UNDERFLOW.bits.toInt()) != 0

    /** True if `OVERFLOW` is set. */
    internal fun overflow(): Boolean = (bits.toInt() and OVERFLOW.bits.toInt()) != 0

    /** True if `INEXACT` is set. */
    internal fun inexact(): Boolean = (bits.toInt() and INEXACT.bits.toInt()) != 0

    internal fun withUnderflow(flag: Boolean): Status = withFlag(flag, UNDERFLOW)

    internal fun withInexact(flag: Boolean): Status = withFlag(flag, INEXACT)

    private fun withFlag(
        flag: Boolean,
        mask: Status,
    ): Status =
        if (flag) {
            Status((bits.toInt() or mask.bits.toInt()).toUByte())
        } else {
            Status((bits.toInt() and mask.bits.toInt().inv()).toUByte())
        }

    internal fun with(rhs: Status): Status = Status((bits.toInt() or rhs.bits.toInt()).toUByte())

    internal companion object {
        /** Default status indicating no errors. */
        internal val OK: Status = Status(0u)

        /** No definable result. */
        internal val INVALID: Status = Status(1u)

        /** Division by zero. */
        internal val DIVIDE_BY_ZERO: Status = Status((1 shl 2).toUByte())

        /** The result exceeds the maximum finite value. */
        internal val OVERFLOW: Status = Status((1 shl 3).toUByte())

        /** The result is subnormal and lost precision. */
        internal val UNDERFLOW: Status = Status((1 shl 4).toUByte())

        /** The finite-precision result does not match that of infinite precision. */
        internal val INEXACT: Status = Status((1 shl 5).toUByte())
    }
}
