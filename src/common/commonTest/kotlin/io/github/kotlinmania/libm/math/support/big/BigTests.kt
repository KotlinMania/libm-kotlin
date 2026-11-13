// port-lint: tests math/support/big/tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.libm.math.support.big

import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private val LOHI_SPLIT: U128 = U128(0xaaaaaaaaaaaaaaaauL, 0xffffffffffffffffuL)

private fun hexu(v: U256): String {
    fun hex64(x: ULong): String = x.toString(16).padStart(16, '0')
    return "0x${hex64(v.hi.high)}${hex64(v.hi.low)}${hex64(v.lo.high)}${hex64(v.lo.low)}"
}

class BigTests {
    @Test
    fun widenU128() {
        assertEquals(
            U256(lo = U128.MAX, hi = U128.ZERO),
            U128Spec.widen(U128.MAX),
        )
        assertEquals(
            U256(lo = LOHI_SPLIT, hi = U128.ZERO),
            U128Spec.widen(LOHI_SPLIT),
        )
    }

    @Test
    fun widenI128() {
        assertEquals(U256.MAX.signed(), I128Spec.widen(I128.fromLong(-1L)))
        assertEquals(
            I256(lo = LOHI_SPLIT, hi = U128.MAX),
            I128Spec.widen(LOHI_SPLIT.toI128()),
        )
        assertEquals(
            U128Spec.widen(U128.MAX),
            I128Spec.zeroWiden(I128.fromLong(-1L)).unsigned(),
        )
    }

    @Test
    fun widenMulU128() {
        val u128MaxDiv2 = U128.MAX shr 1
        val u128Two = U128.fromUInt(2u)
        val u128MaxMinus1 = U128.MAX - U128.ONE
        val u1281234 = U128.fromUInt(1234u)
        val tests =
            listOf(
                Triple(u128MaxDiv2, u128Two, U256(lo = u128MaxMinus1, hi = U128.ZERO)),
                Triple(U128.MAX, u128Two, U256(lo = u128MaxMinus1, hi = U128.ONE)),
                Triple(U128.MAX, U128.MAX, U256(lo = U128.ONE, hi = u128MaxMinus1)),
                Triple(U128.ZERO, U128.ZERO, U256.ZERO),
                Triple(u1281234, U128.ZERO, U256.ZERO),
                Triple(U128.ZERO, u1281234, U256.ZERO),
            )

        var hasErrors = false
        for ((i, entry) in tests.withIndex()) {
            val (a, b, exp) = entry
            val res = U128Spec.widenMul(a, b)
            val resZ = U128Spec.zeroWidenMul(a, b)
            assertEquals(res, resZ)
            if (res != exp) {
                hasErrors = true
                println("FAILURE ($i): expected ${hexu(exp)}, got ${hexu(res)}")
            }
        }
        assertFalse(hasErrors)
    }

    @Test
    fun notU256() {
        assertEquals(U256.MAX, U256.ZERO.inv())
    }

    @Test
    fun shrU256() {
        val onlyLow =
            listOf(
                U128.ONE,
                U128.fromUShort(UShort.MAX_VALUE),
                U128.fromUInt(UInt.MAX_VALUE),
                U128.fromULong(ULong.MAX_VALUE),
                U128.MAX,
            )
        var hasErrors = false

        for (base in onlyLow) {
            for (perturb in 0u until 10u) {
                val p = U128.fromUInt(perturb)
                val sum = base + p
                val a = if (sum < base) U128.MAX else sum
                for (shift in 0u until 128u) {
                    val res = U128Spec.widen(a) shr shift
                    val expected = U128Spec.widen(a shr shift.toInt())
                    if (res != expected) {
                        hasErrors = true
                    }
                }
            }
        }

        val u64MaxAsU128 = U128.fromULong(ULong.MAX_VALUE)
        val bit64 = U128(1uL, 0uL)
        val check =
            listOf(
                Triple(U256.MAX, 1u, U256(lo = U128.MAX, hi = U128.MAX shr 1)),
                Triple(U256.MAX, 5u, U256(lo = U128.MAX, hi = U128.MAX shr 5)),
                Triple(U256.MAX, 63u, U256(lo = U128.MAX, hi = u64MaxAsU128 or bit64)),
                Triple(U256.MAX, 64u, U256(lo = U128.MAX, hi = u64MaxAsU128)),
                Triple(U256.MAX, 65u, U256(lo = U128.MAX, hi = U128.fromULong(ULong.MAX_VALUE shr 1))),
                Triple(U256.MAX, 127u, U256(lo = U128.MAX, hi = U128.ONE)),
                Triple(U256.MAX, 128u, U256(lo = U128.MAX, hi = U128.ZERO)),
                Triple(U256.MAX, 129u, U256(lo = U128.MAX shr 1, hi = U128.ZERO)),
                Triple(U256.MAX, 191u, U256(lo = u64MaxAsU128 or bit64, hi = U128.ZERO)),
                Triple(U256.MAX, 192u, U256(lo = u64MaxAsU128, hi = U128.ZERO)),
                Triple(U256.MAX, 193u, U256(lo = u64MaxAsU128 shr 1, hi = U128.ZERO)),
                Triple(U256.MAX, 254u, U256(lo = U128.fromUInt(0b11u), hi = U128.ZERO)),
                Triple(U256.MAX, 255u, U256(lo = U128.ONE, hi = U128.ZERO)),
                Triple(
                    U256(hi = LOHI_SPLIT, lo = U128.ZERO),
                    64u,
                    U256(
                        lo = U128(0xffffffffffffffffuL, 0x0000000000000000uL),
                        hi = U128(0uL, 0xaaaaaaaaaaaaaaaauL),
                    ),
                ),
            )

        for ((input, shift, expected) in check) {
            val res = input shr shift
            if (res != expected) {
                hasErrors = true
            }
        }

        assertFalse(hasErrors)
    }

    // Rust #[cfg(debug_assertions)] `shr_u256_overflow` panics on `>> 256` via debug shift overflow; Kotlin `U256.shr` implements the release `#[cfg(not(debug_assertions))]` zeroing contract below.
    @Test
    fun shrU256Overflow() {
        assertEquals(U256.ZERO, U256.MAX shr 256u)
        assertEquals(U256.ZERO, U256.MAX shr 257u)
        assertEquals(U256.ZERO, U256.MAX shr UInt.MAX_VALUE)
    }
}
