# ==== zimbabwe-national-registration-number
def _validate_compact(s: str) -> ErrorKind | None:
    # The check letters in order of remainder, 0 to 22.
    letters = "ZABCDEFGHJKLMNPQRSTVWXY"
    # Only digits and upper-case letters may appear once separators are removed.
    if not _is_upper_alnum(s):
        return ErrorKind.CHARACTERS
    # Two office digits, six or seven serial digits, one letter and two district digits.
    if not 11 <= len(s) <= 12:
        return ErrorKind.LENGTH
    n = len(s)
    letter = s[n - 3]
    # Everything but the third-last character is digits and that character is a letter, else
    # Structure.
    if not (_is_digits(s[: n - 3]) and "A" <= letter <= "Z" and _is_digits(s[n - 2 :])):
        return ErrorKind.STRUCTURE
    # The office code and serial as one number, modulo 23, indexes the letter table; a
    # different letter is Checksum.
    index = _modulo(s[: n - 3], 23)
    return None if letters[index] == letter else ErrorKind.CHECKSUM
# TESTS
def test_covers_worked_cases() -> None:
    expect("63123456B7", ErrorKind.LENGTH)
    expect("63123456778", ErrorKind.STRUCTURE)
    expect("63-123456C78", ErrorKind.CHECKSUM)
    expect("70-128273H70", None)
    expect("70-1282730L70", None)
    expect("08-123456S08", None)
