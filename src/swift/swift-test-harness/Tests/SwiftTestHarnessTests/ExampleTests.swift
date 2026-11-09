import Testing
import Libm

@Suite("Libm Swift Export Tests")
struct LibmExportTests {
    @Test("Double ceil preserves the Kotlin bit-pattern oracle")
    func ceilDouble() {
        let cases: [(Double, Double)] = [(0.1, 1), (-0.1, -0.0), (0.9, 1), (-0.9, -0.0), (1.1, 2), (-1.1, -1), (1.9, 2), (-1.9, -1), (2.9, 3)]
        for (input, expected) in cases {
            let actual: Double = ExportedKotlinPackages.io.github.kotlinmania.libm.ceil(x: input)
            #expect(actual.bitPattern == expected.bitPattern)
        }
    }

    @Test("Float ceil preserves the Kotlin bit-pattern oracle")
    func ceilFloat() {
        let cases: [(Float, Float)] = [(0.1, 1), (-0.1, -0.0), (0.9, 1), (-0.9, -0.0), (1.1, 2), (-1.1, -1), (1.9, 2), (-1.9, -1), (2.9, 3)]
        for (input, expected) in cases {
            let actual: Float = ExportedKotlinPackages.io.github.kotlinmania.libm.ceil(x: input)
            #expect(actual.bitPattern == expected.bitPattern)
        }
    }

    @Test("Double floor matches the Kotlin scalar oracle")
    func floorDouble() {
        let cases: [(Double, Double)] = [(0.1, 0), (-0.1, -1), (0.9, 0), (-0.9, -1), (1.1, 1), (-1.1, -2), (1.9, 1), (-1.9, -2), (2.9, 2)]
        for (input, expected) in cases {
            let actual: Double = ExportedKotlinPackages.io.github.kotlinmania.libm.floor(x: input)
            #expect(actual == expected)
        }
    }

    @Test("Float floor matches the Kotlin scalar oracle")
    func floorFloat() {
        let cases: [(Float, Float)] = [(0.5, 0), (0.1, 0), (-0.1, -1), (0.9, 0), (-0.9, -1), (1.1, 1), (-1.1, -2), (1.9, 1), (-1.9, -2), (2.9, 2)]
        for (input, expected) in cases {
            let actual: Float = ExportedKotlinPackages.io.github.kotlinmania.libm.floor(x: input)
            #expect(actual == expected)
        }
    }

    @Test("Double copysign matches the Kotlin bit-pattern oracle")
    func copysignDouble() {
        let values: [Double] = [0, -0.0, 1, -1, .infinity, -.infinity]
        for magnitude in values {
            for sign in [Double(0), Double(-0.0)] {
                let actual: Double = ExportedKotlinPackages.io.github.kotlinmania.libm.copysign(x: magnitude, y: sign)
                let expected = (magnitude.bitPattern & 0x7fff_ffff_ffff_ffff) | (sign.bitPattern & 0x8000_0000_0000_0000)
                #expect(actual.bitPattern == expected)
            }
        }
        for magnitude in [Double.nan, Double(bitPattern: Double.nan.bitPattern | 0x8000_0000_0000_0000)] {
            for sign in [Double.nan, Double(bitPattern: Double.nan.bitPattern | 0x8000_0000_0000_0000)] {
                let actual: Double = ExportedKotlinPackages.io.github.kotlinmania.libm.copysign(x: magnitude, y: sign)
                // Kotlin toBits canonicalizes the NaN values used by CopysignTest.
                #expect(actual.bitPattern & 0x8000_0000_0000_0000 == 0)
            }
        }
    }

    @Test("Float copysign matches the Kotlin bit-pattern oracle")
    func copysignFloat() {
        let values: [Float] = [0, -0.0, 1, -1, .infinity, -.infinity]
        for magnitude in values {
            for sign in [Float(0), Float(-0.0)] {
                let actual: Float = ExportedKotlinPackages.io.github.kotlinmania.libm.copysign(x: magnitude, y: sign)
                let expected = (magnitude.bitPattern & 0x7fff_ffff) | (sign.bitPattern & 0x8000_0000)
                #expect(actual.bitPattern == expected)
            }
        }
        for magnitude in [Float.nan, Float(bitPattern: Float.nan.bitPattern | 0x8000_0000)] {
            for sign in [Float.nan, Float(bitPattern: Float.nan.bitPattern | 0x8000_0000)] {
                let actual: Float = ExportedKotlinPackages.io.github.kotlinmania.libm.copysign(x: magnitude, y: sign)
                // Kotlin toBits canonicalizes the NaN values used by CopysignTest.
                #expect(actual.bitPattern & 0x8000_0000 == 0)
            }
        }
    }

    @Test("Exported singleton calls retain concrete scalar results")
    func singletonCalls() {
        let math = ExportedKotlinPackages.io.github.kotlinmania.libm.Libm.shared
        #expect(math.ceil(x: Double(1.1)) == Double(2))
        #expect(math.floor(x: Double(-1.1)) == Double(-2))
        #expect(math.copysign(x: Double(1), y: Double(-0.0)) == Double(-1))
    }
}
