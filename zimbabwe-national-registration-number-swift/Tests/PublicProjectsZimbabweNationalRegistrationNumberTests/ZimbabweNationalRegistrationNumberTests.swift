import Foundation
import XCTest
import PublicProjectsZimbabweNationalRegistrationNumber

final class ZimbabweNationalRegistrationNumberTests: XCTestCase {
    /// Every worked example in spec/index.md, with its documented result (nil when valid).
    let worked: [(String, ErrorKind?)] = [
        ("63-123456B78", nil),
        ("63123456B7", .length),
        ("63123456778", .structure),
        ("63-123456C78", .checksum),
        ("70-128273H70", nil),
        ("70-1282730L70", nil),
        ("08-123456S08", nil),
        ("§3-123456B78", .characters),
    ]

    /// Asserts the result of `validate` for one value; nil means valid.
    func expect(_ value: String, _ want: ErrorKind?, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(ZimbabweNationalRegistrationNumber.validate(value), want, "validate(\(value.debugDescription))", file: file, line: line)
    }

    /// Asserts that two strings have the same UTF-8 bytes (String == would allow canonical
    /// equivalents).
    func sameBytes(_ a: String, _ b: String, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(Array(a.utf8), Array(b.utf8), "\(a.debugDescription) != \(b.debugDescription)", file: file, line: line)
    }

    func testExampleIsValidAndEveryConstructorAgrees() throws {
        expect("63-123456B78", nil)
        XCTAssertTrue(ZimbabweNationalRegistrationNumber.isValid("63-123456B78"))
        let id = try ZimbabweNationalRegistrationNumber.parse("63-123456B78")
        sameBytes(id.value, ZimbabweNationalRegistrationNumber.compact("63-123456B78"))
        sameBytes(id.value, "63123456B78")
        sameBytes(id.description, id.value)
        XCTAssertEqual(ZimbabweNationalRegistrationNumber("63-123456B78"), id)
        XCTAssertEqual(ZimbabweNationalRegistrationNumber(id.description), id)
        XCTAssertEqual(try ZimbabweNationalRegistrationNumber.parse(ZimbabweNationalRegistrationNumber.compact("63-123456B78")), id, "two spellings of one identifier differ")
        XCTAssertEqual(Set([id, try ZimbabweNationalRegistrationNumber.parse(ZimbabweNationalRegistrationNumber.compact("63-123456B78"))]).count, 1)
        XCTAssertFalse(id < id)
        let data = try JSONEncoder().encode([id])
        let encoder = JSONEncoder()
        encoder.outputFormatting = .withoutEscapingSlashes
        XCTAssertEqual(String(decoding: try encoder.encode([id]), as: UTF8.self), "[\"63123456B78\"]")
        XCTAssertEqual(try JSONDecoder().decode([ZimbabweNationalRegistrationNumber].self, from: data), [id])
        XCTAssertThrowsError(try JSONDecoder().decode([ZimbabweNationalRegistrationNumber].self, from: Data("[\"§3-123456B78\"]".utf8)))
    }

    func testWorkedExamples() {
        for (value, want) in worked {
            expect(value, want)
            XCTAssertEqual(ZimbabweNationalRegistrationNumber.isValid(value), want == nil, "isValid(\(value.debugDescription)) disagrees with validate")
            XCTAssertEqual(ZimbabweNationalRegistrationNumber(value) == nil, want != nil)
            do {
                let id = try ZimbabweNationalRegistrationNumber.parse(value)
                XCTAssertNil(want, "parse(\(value.debugDescription)) accepted")
                sameBytes(id.value, ZimbabweNationalRegistrationNumber.compact(value))
            } catch {
                XCTAssertEqual(error as? ErrorKind, want, "parse(\(value.debugDescription)) threw \(error)")
            }
        }
    }

    func testCompactIsIdempotent() {
        for (value, want) in worked {
            let once = ZimbabweNationalRegistrationNumber.compact(value)
            sameBytes(ZimbabweNationalRegistrationNumber.compact(once), once)
            expect(once, want)
        }
    }

    func testValidationIsTotal() {
        let scalars = Array("63-123456B78".unicodeScalars)
        let replacements: [Unicode.Scalar] = ["é", "€", "𝟘", "\u{0}", "a", "Z", "-", " ", "\u{301}"]
        for i in scalars.indices {
            for r in replacements {
                var copied = scalars
                copied[i] = r
                let value = String(String.UnicodeScalarView(copied))
                _ = ZimbabweNationalRegistrationNumber.validate(value)
                _ = ZimbabweNationalRegistrationNumber.compact(value)
                _ = ZimbabweNationalRegistrationNumber(value)
            }
        }
        for i in 0..<max(scalars.count - 1, 0) {
            for r in ["é", "ß", "Ñ", "𝟘", "e\u{301}", "🇬🇧"] {
                let value = String(String.UnicodeScalarView(scalars[..<i])) + r + String(String.UnicodeScalarView(scalars[(i + 2)...]))
                _ = ZimbabweNationalRegistrationNumber.validate(value)
            }
        }
        for n in 0..<40 {
            for c in ["0", "9", "A", "é", "€", "§"] {
                _ = ZimbabweNationalRegistrationNumber.validate(String(repeating: c, count: n))
            }
        }
        // Swift strings are always valid Unicode; decoding invalid UTF-8 gives U+FFFD.
        _ = ZimbabweNationalRegistrationNumber.validate(String(decoding: [0xFF, 0xFE], as: UTF8.self))
    }

    func testErrorsNameTheRuleAndNeverEchoTheInput() {
        let error = ZimbabweNationalRegistrationNumber.validate("§3-123456B78")
        XCTAssertEqual(error, .characters)
        XCTAssertEqual(error?.description, "characters that cannot appear in this identifier")
        XCTAssertFalse(String(describing: error).contains("§"))
        XCTAssertEqual(ErrorKind.checksum.description, "the check digit or check letter does not match")
        XCTAssertEqual(ErrorKind.allCases.map(\.rawValue), ["Characters", "Length", "Checksum", "Date", "Structure"])
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    func testCoversWorkedCases() {
        expect("63123456B7", .length)
        expect("63123456778", .structure)
        expect("63-123456C78", .checksum)
        expect("70-128273H70", nil)
        expect("70-1282730L70", nil)
        expect("08-123456S08", nil)
    }
}
