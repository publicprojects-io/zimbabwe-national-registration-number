// ==== zimbabwe-national-registration-number
private static E? ValidateCompact(string s)
{
    // The check letters in order of remainder, 0 to 22.
    const string Letters = "ZABCDEFGHJKLMNPQRSTVWXY";
    // Only digits and upper-case letters may appear once separators are removed.
    if (!IsUpperAlnum(s))
    {
        return E.Characters;
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (s.Length is not (11 or 12))
    {
        return E.Length;
    }
    var n = s.Length;
    var letter = s[n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(IsDigits(s[..(n - 3)]) && letter is >= 'A' and <= 'Z' && IsDigits(s[(n - 2)..])))
    {
        return E.Structure;
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    return Letters[Modulo(s[..(n - 3)], 23)] == letter ? null : E.Checksum;
}
// TESTS
/// <summary>Covers worked cases.</summary>
[Fact]
public void CoversWorkedCases()
{
    Assert.Equal(E.Length, Id.Validate("63123456B7"));
    Assert.Equal(E.Structure, Id.Validate("63123456778"));
    Assert.Equal(E.Checksum, Id.Validate("63-123456C78"));
    Assert.Null(Id.Validate("70-128273H70"));
    Assert.Null(Id.Validate("70-1282730L70"));
    Assert.Null(Id.Validate("08-123456S08"));
}
