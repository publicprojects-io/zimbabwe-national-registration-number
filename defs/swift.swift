// ==== zimbabwe-national-registration-number
private func validateCompact(_ s: [UInt8]) -> ErrorKind? {
    // The check letters in order of remainder, 0 to 22.
    let letters = Array("ZABCDEFGHJKLMNPQRSTVWXY".utf8)
    // Only digits and upper-case letters may appear once separators are removed.
    if !isUpperAlnum(s) {
        return .characters
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if !(11...12).contains(s.count) {
        return .length
    }
    let n = s.count
    let letter = s[n - 3]
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if !(isDigits(s[..<(n - 3)]) && isUpper(s[(n - 3)..<(n - 2)]) && isDigits(s[(n - 2)...])) {
        return .structure
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    if letters[modulo(s[..<(n - 3)], 23)] == letter {
        return nil
    }
    return .checksum
}
// TESTS
func testCoversWorkedCases() {
    expect("63123456B7", .length)
    expect("63123456778", .structure)
    expect("63-123456C78", .checksum)
    expect("70-128273H70", nil)
    expect("70-1282730L70", nil)
    expect("08-123456S08", nil)
}
