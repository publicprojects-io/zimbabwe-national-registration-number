// ==== zimbabwe-national-registration-number
private static function validateCompact(string $s): ?ErrorKind
{
    // The check letters in order of remainder, 0 to 22.
    $letters = 'ZABCDEFGHJKLMNPQRSTVWXY';
    // Only digits and upper-case letters may appear once separators are removed.
    if (!self::isUpperAlnum($s)) {
        return ErrorKind::Characters;
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    $n = strlen($s);
    if ($n < 11 || $n > 12) {
        return ErrorKind::Length;
    }
    $letter = $s[$n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(self::isDigits(substr($s, 0, $n - 3)) && self::isUpper($letter) && self::isDigits(substr($s, $n - 2)))) {
        return ErrorKind::Structure;
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    $index = self::modulo(substr($s, 0, $n - 3), 23);
    return $letters[$index] === $letter ? null : ErrorKind::Checksum;
}
// TESTS
public function testCoversWorkedCases(): void
{
    $this->expect('63123456B7', ErrorKind::Length);
    $this->expect('63123456778', ErrorKind::Structure);
    $this->expect('63-123456C78', ErrorKind::Checksum);
    $this->expect('70-128273H70', null);
    $this->expect('70-1282730L70', null);
    $this->expect('08-123456S08', null);
}
