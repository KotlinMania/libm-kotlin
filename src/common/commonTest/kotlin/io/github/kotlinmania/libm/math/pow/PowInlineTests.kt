// port-lint: tests math/pow.rs
package io.github.kotlinmania.libm.math.pow

import io.github.kotlinmania.libm.math.support.floattraits.F64Spec
import kotlin.math.E
import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val POS_ZERO: DoubleArray = doubleArrayOf(0.0)
private val NEG_ZERO: DoubleArray = doubleArrayOf(-0.0)
private val POS_ONE: DoubleArray = doubleArrayOf(1.0)
private val NEG_ONE: DoubleArray = doubleArrayOf(-1.0)
private val POS_FLOATS: DoubleArray = doubleArrayOf(99.0 / 70.0, E, PI)
private val NEG_FLOATS: DoubleArray = doubleArrayOf(-99.0 / 70.0, -E, -PI)
private val POS_SMALL_FLOATS: DoubleArray =
    doubleArrayOf(1.0 / 2.0, F64Spec.minPositiveNormal, F64Spec.epsilon)
private val NEG_SMALL_FLOATS: DoubleArray =
    doubleArrayOf(-(1.0 / 2.0), -F64Spec.minPositiveNormal, -F64Spec.epsilon)
private val POS_EVENS: DoubleArray = doubleArrayOf(2.0, 6.0, 8.0, 10.0, 22.0, 100.0, F64Spec.max)
private val NEG_EVENS: DoubleArray = doubleArrayOf(F64Spec.min, -100.0, -22.0, -10.0, -8.0, -6.0, -2.0)
private val POS_ODDS: DoubleArray = doubleArrayOf(3.0, 7.0)
private val NEG_ODDS: DoubleArray = doubleArrayOf(-7.0, -3.0)
private val NANS: DoubleArray = doubleArrayOf(Double.NaN)
private val POS_INF: DoubleArray = doubleArrayOf(Double.POSITIVE_INFINITY)
private val NEG_INF: DoubleArray = doubleArrayOf(Double.NEGATIVE_INFINITY)

private val ALL: List<DoubleArray> =
    listOf(
        POS_ZERO,
        NEG_ZERO,
        NANS,
        NEG_SMALL_FLOATS,
        POS_SMALL_FLOATS,
        NEG_FLOATS,
        POS_FLOATS,
        NEG_EVENS,
        POS_EVENS,
        NEG_ODDS,
        POS_ODDS,
        NEG_INF,
        POS_INF,
        NEG_ONE,
        POS_ONE,
    )

private val POS: List<DoubleArray> =
    listOf(POS_ZERO, POS_ODDS, POS_ONE, POS_FLOATS, POS_EVENS, POS_INF)

private val NEG: List<DoubleArray> =
    listOf(NEG_ZERO, NEG_ODDS, NEG_ONE, NEG_FLOATS, NEG_EVENS, NEG_INF)

private fun powTest(
    base: Double,
    exponent: Double,
    expected: Double,
) {
    val res = pow(base, exponent)
    assertTrue(
        if (expected.isNaN()) {
            res.isNaN()
        } else {
            pow(base, exponent) == expected
        },
        "$base ** $exponent was $res instead of $expected",
    )
}

private fun testSetsAsBase(
    sets: List<DoubleArray>,
    exponent: Double,
    expected: Double,
) {
    for (s in sets) {
        for (v in s) {
            powTest(v, exponent, expected)
        }
    }
}

private fun testSetsAsExponent(
    base: Double,
    sets: List<DoubleArray>,
    expected: Double,
) {
    for (s in sets) {
        for (v in s) {
            powTest(base, v, expected)
        }
    }
}

private fun testSets(
    sets: List<DoubleArray>,
    computed: (Double) -> Double,
    expected: (Double) -> Double,
) {
    for (s in sets) {
        for (v in s) {
            val exp = expected(v)
            val res = computed(v)
            assertTrue(
                if (exp.isNaN()) {
                    res.isNaN()
                } else {
                    exp == res
                },
                "test for $v was $res instead of $exp",
            )
        }
    }
}

class PowInlineTests {
    @Test
    fun zeroAsExponent() {
        testSetsAsBase(ALL, 0.0, 1.0)
        testSetsAsBase(ALL, -0.0, 1.0)
    }

    @Test
    fun oneAsBase() {
        testSetsAsExponent(1.0, ALL, 1.0)
    }

    @Test
    fun nanInputs() {
        // NAN as the base: (f64::NAN ^ anything *but 0* should be f64::NAN)
        testSetsAsExponent(Double.NaN, ALL.subList(2, ALL.size), Double.NaN)

        // f64::NAN as the exponent: (anything *but 1* ^ f64::NAN should be f64::NAN)
        testSetsAsBase(ALL.subList(0, ALL.size - 2), Double.NaN, Double.NaN)
    }

    @Test
    fun infinityAsBase() {
        // (+Infinity ^ positive anything but 0 and f64::NAN should be +Infinity)
        testSetsAsExponent(Double.POSITIVE_INFINITY, POS.subList(1, POS.size), Double.POSITIVE_INFINITY)

        // (+Infinity ^ negative anything except 0 and f64::NAN should be 0.0)
        testSetsAsExponent(Double.POSITIVE_INFINITY, NEG.subList(1, NEG.size), 0.0)

        // (-Infinity ^ positive odd ints should be -Infinity)
        testSetsAsExponent(Double.NEGATIVE_INFINITY, listOf(POS_ODDS), Double.NEGATIVE_INFINITY)

        // (-Infinity ^ anything but odd ints should be == -0 ^ (-anything))
        testSets(
            ALL,
            { v -> pow(Double.NEGATIVE_INFINITY, v) },
            { v -> pow(-0.0, -v) },
        )
    }

    @Test
    fun infinityAsExponent() {
        // Positive/Negative base greater than 1:
        testSetsAsBase(ALL.subList(5, ALL.size - 2), Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY)
        testSetsAsBase(ALL.subList(5, ALL.size - 2), Double.NEGATIVE_INFINITY, 0.0)

        // Positive/Negative base less than 1:
        val baseBelowOne = listOf(POS_ZERO, NEG_ZERO, NEG_SMALL_FLOATS, POS_SMALL_FLOATS)
        testSetsAsBase(baseBelowOne, Double.POSITIVE_INFINITY, 0.0)
        testSetsAsBase(baseBelowOne, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)

        // Positive/Negative 1 as the base:
        val unitBases = listOf(NEG_ONE, POS_ONE)
        testSetsAsBase(unitBases, Double.POSITIVE_INFINITY, 1.0)
        testSetsAsBase(unitBases, Double.NEGATIVE_INFINITY, 1.0)
    }

    @Test
    fun zeroAsBase() {
        testSetsAsExponent(0.0, POS.subList(1, POS.size), 0.0)
        testSetsAsExponent(0.0, NEG.subList(1, NEG.size), Double.POSITIVE_INFINITY)
        testSetsAsExponent(-0.0, POS.subList(3, POS.size), 0.0)
        testSetsAsExponent(-0.0, NEG.subList(3, NEG.size), Double.POSITIVE_INFINITY)
        testSetsAsExponent(-0.0, listOf(POS_ODDS), -0.0)
        testSetsAsExponent(-0.0, listOf(NEG_ODDS), Double.NEGATIVE_INFINITY)
    }

    @Test
    fun specialCases() {
        // One as the exponent:
        testSets(ALL, { v -> pow(v, 1.0) }, { v -> v })

        // Negative One as the exponent:
        testSets(ALL, { v -> pow(v, -1.0) }, { v -> 1.0 / v })

        // Factoring -1 out:
        for (intSet in listOf(POS_ZERO, NEG_ZERO, POS_ONE, NEG_ONE, POS_EVENS, NEG_EVENS)) {
            for (intExp in intSet) {
                testSets(
                    ALL,
                    { v -> pow(-v, intExp) },
                    { v -> pow(-1.0, intExp) * pow(v, intExp) },
                )
            }
        }

        // Negative base (imaginary results):
        for (set in NEG.subList(1, NEG.size - 1)) {
            for (v in set) {
                testSets(ALL.subList(3, 7), { exp -> pow(v, exp) }, { Double.NaN })
            }
        }
    }

    @Test
    fun normalCases() {
        assertEquals((1 shl 20).toDouble(), pow(2.0, 20.0))
        assertEquals(-1.0, pow(-1.0, 9.0))
        assertTrue(pow(-1.0, 2.2).isNaN())
        assertTrue(pow(-1.0, -1.14).isNaN())
    }
}
