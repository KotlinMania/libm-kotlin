import Testing
import Libm
import RustLang
import KotlinStdlib
import ExportedKotlinPackages

@Suite("Libm Swift Export Tests")
struct LibmExportTests {
    typealias MathPkg = ExportedKotlinPackages.io.github.kotlinmania.libm.math
    typealias CorePkg = ExportedKotlinPackages.io.github.kotlinmania.rustlang.core

    @Test("Double and Float ceil preserve IEEE-754 bit patterns across Swift boundary")
    func ceilBitPatterns() {
        let f64Cases: [(Double, Double)] = [
            (0.1, 1.0), (-0.1, -0.0), (0.9, 1.0), (-0.9, -0.0),
            (1.1, 2.0), (-1.1, -1.0), (1.9, 2.0), (-1.9, -1.0), (2.9, 3.0),
        ]
        for (input, expected) in f64Cases {
            let actual = MathPkg.ceil.ceil(x: input)
            #expect(actual.bitPattern == expected.bitPattern)
        }

        let f32Cases: [(Float, Float)] = [
            (0.1, 1.0), (-0.1, -0.0), (0.9, 1.0), (-0.9, -0.0),
            (1.1, 2.0), (-1.1, -1.0), (1.9, 2.0), (-1.9, -1.0), (2.9, 3.0),
        ]
        for (input, expected) in f32Cases {
            let actual = MathPkg.ceil.ceilf(x: input)
            #expect(actual.bitPattern == expected.bitPattern)
        }
    }

    @Test("Double and Float floor match scalar oracle across Swift boundary")
    func floorValues() {
        let f64Cases: [(Double, Double)] = [
            (0.1, 0.0), (-0.1, -1.0), (0.9, 0.0), (-0.9, -1.0),
            (1.1, 1.0), (-1.1, -2.0), (1.9, 1.0), (-1.9, -2.0), (2.9, 2.0),
        ]
        for (input, expected) in f64Cases {
            #expect(MathPkg.floor.floor(x: input) == expected)
        }

        let f32Cases: [(Float, Float)] = [
            (0.5, 0.0), (0.1, 0.0), (-0.1, -1.0), (0.9, 0.0), (-0.9, -1.0),
            (1.1, 1.0), (-1.1, -2.0), (1.9, 1.0), (-1.9, -2.0), (2.9, 2.0),
        ]
        for (input, expected) in f32Cases {
            #expect(MathPkg.floor.floorf(x: input) == expected)
        }
    }

    @Test("IEEE-754 copysign preserves sign bits including NaN payloads")
    func copysignBitPatterns() {
        let f64Values: [Double] = [0.0, -0.0, 1.0, -1.0, .infinity, -.infinity]
        for magnitude in f64Values {
            for sign in [Double(0.0), Double(-0.0)] {
                let actual = MathPkg.copysign.copysign(x: magnitude, y: sign)
                let expected = (magnitude.bitPattern & 0x7fff_ffff_ffff_ffff) | (sign.bitPattern & 0x8000_0000_0000_0000)
                #expect(actual.bitPattern == expected)
            }
        }
        let posNan64 = Double(bitPattern: 0x7ff8_0000_0000_0000)
        let negNan64 = Double(bitPattern: 0xfff8_0000_0000_0000)
        for magnitude in [posNan64, negNan64] {
            for sign in [posNan64, negNan64] {
                let actual = MathPkg.copysign.copysign(x: magnitude, y: sign)
                #expect((actual.bitPattern & 0x8000_0000_0000_0000) == (sign.bitPattern & 0x8000_0000_0000_0000))
            }
        }

        let posNan32 = Float(bitPattern: 0x7fc0_0000)
        let negNan32 = Float(bitPattern: 0xffc0_0000)
        for magnitude in [posNan32, negNan32] {
            for sign in [posNan32, negNan32] {
                let actual = MathPkg.copysign.copysignf(x: magnitude, y: sign)
                #expect((actual.bitPattern & 0x8000_0000) == (sign.bitPattern & 0x8000_0000))
            }
        }
    }

    @Test("Transcendental functions and structured result records cross Swift boundary")
    func transcendentalAndStructuredResults() {
        #expect(MathPkg.cbrt.cbrt(x: 27.0) == 3.0)
        #expect(MathPkg.hypot.hypot(x: 3.0, y: 4.0) == 5.0)
        #expect(MathPkg.pow.pow(x: 2.0, y: 10.0) == 1024.0)
        #expect(MathPkg.erf.erf(x: 0.0).bitPattern == Double(0.0).bitPattern)
        #expect(MathPkg.erf.erfc(x: 0.0) == 1.0)
        #expect(MathPkg.tgamma.tgamma(x: 5.0) == 24.0)

        let sc = MathPkg.sincos.sincos(x: 0.0)
        #expect(sc.sin == 0.0)
        #expect(sc.cos == 1.0)

        let fr = MathPkg.frexp.frexp(x: 12.0)
        #expect(fr.significand == 0.75)
        #expect(fr.exponent == 4)

        let mf = MathPkg.modf.modf(x: 3.25)
        #expect(mf.fractional == 0.25)
        #expect(mf.integral == 3.0)

        let rq = MathPkg.remquo.remquo(x: 10.0, y: 3.0)
        #expect(rq.remainder == 1.0)
        #expect(rq.quotient == 3)

        let lg = MathPkg.lgammar.lgammaR(x: 5.0)
        #expect(lg.sign == 1)
        #expect(abs(lg.value - MathPkg.log.log(x: 24.0)) < 1e-12)
    }

    @Test("F16, F128, and Libm singleton helper cross Swift boundary")
    func extendedWidthsAndLibmSingleton() {
        let f16Nine = CorePkg.F16.Companion.shared.fromFloat(value: 9.0)
        let f16Three = MathPkg.sqrt.sqrtf16(x: f16Nine)
        #expect(f16Three.toFloat() == 3.0)

        let f128Sixteen = CorePkg.F128.Companion.shared.fromDouble(value: 16.0)
        let f128Four = MathPkg.sqrt.sqrtf128(x: f128Sixteen)
        #expect(f128Four.toDouble() == 4.0)

        let math = ExportedKotlinPackages.io.github.kotlinmania.libm.libmhelper.Libm.shared
        #expect(math.ceil(x: Double(1.1)) == Double(2.0))
        #expect(math.floor(x: Double(-1.1)) == Double(-2.0))
        #expect(math.copysign(x: Double(1.0), y: Double(-0.0)) == Double(-1.0))
        #expect(math.frexp(x: Double(8.0)).exponent == 4)
    }
}
