// ==== zimbabwe-national-registration-number
// EXAMPLE: "63-123456B78"
/// Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office
/// code, a six- or seven-digit serial, a check letter and a two-digit district code. The check
/// letter is the office code and serial read as one number, modulo 23, looked up in
/// ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General
/// does not publish it; it is reconstructed from issued numbers, so a checksum failure
/// deserves a second look.
fn validate_compact(s: &str) -> Result<(), E> {
    // The check letters in order of remainder, 0 to 22.
    const LETTERS: &[u8] = b"ZABCDEFGHJKLMNPQRSTVWXY";
    // Only digits and upper-case letters may appear once separators are removed.
    if !is_upper_alnum(s) {
        return Err(E::Characters);
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if !(11..=12).contains(&s.len()) {
        return Err(E::Length);
    }
    let n = s.len();
    let letter = s.as_bytes()[n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if !(is_digits(&s[..n - 3]) && letter.is_ascii_uppercase() && is_digits(&s[n - 2..])) {
        return Err(E::Structure);
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    let index = usize::try_from(modulo(&s[..n - 3], 23)).unwrap_or(0);
    if LETTERS[index] == letter { Ok(()) } else { Err(E::Checksum) }
}
// TESTS
#[test]
fn covers_worked_cases() {
    assert_eq!(validate("63123456B7"), Err(E::Length));
    assert_eq!(validate("63123456778"), Err(E::Structure));
    assert_eq!(validate("63-123456C78"), Err(E::Checksum));
    assert_eq!(validate("70-128273H70"), Ok(()));
    assert_eq!(validate("70-1282730L70"), Ok(()));
    assert_eq!(validate("08-123456S08"), Ok(()));
}
