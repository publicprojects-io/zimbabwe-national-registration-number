<?php

declare(strict_types=1);

namespace PublicProjects\ZimbabweNationalRegistrationNumber\Tests;

use PHPUnit\Framework\Attributes\DataProvider;
use PHPUnit\Framework\TestCase;
use PublicProjects\ZimbabweNationalRegistrationNumber\ErrorKind;
use PublicProjects\ZimbabweNationalRegistrationNumber\IdentifierException;
use PublicProjects\ZimbabweNationalRegistrationNumber\ZimbabweNationalRegistrationNumber;

final class ZimbabweNationalRegistrationNumberTest extends TestCase
{
    /**
     * Every worked example in spec/index.md, with its documented result (null when valid).
     *
     * @return list<array{string, ?ErrorKind}>
     */
    public static function worked(): array
    {
        return [
            ['63-123456B78', null],
            ['63123456B7', ErrorKind::Length],
            ['63123456778', ErrorKind::Structure],
            ['63-123456C78', ErrorKind::Checksum],
            ['70-128273H70', null],
            ['70-1282730L70', null],
            ['08-123456S08', null],
            ['§3-123456B78', ErrorKind::Characters],
        ];
    }

    /**
     * Asserts the result of validate for one value; a null expected kind means valid.
     */
    private function expect(string $value, ?ErrorKind $expected): void
    {
        self::assertSame($expected, ZimbabweNationalRegistrationNumber::validate($value), $value);
    }

    public function testExampleIsValidAndEveryConstructorAgrees(): void
    {
        $this->expect('63-123456B78', null);
        self::assertTrue(ZimbabweNationalRegistrationNumber::isValid('63-123456B78'));
        $id = ZimbabweNationalRegistrationNumber::parse('63-123456B78');
        self::assertSame(ZimbabweNationalRegistrationNumber::compact('63-123456B78'), $id->value());
        self::assertSame('63123456B78', $id->value());
        self::assertSame($id->value(), (string) $id);
        $again = ZimbabweNationalRegistrationNumber::tryParse('63-123456B78');
        self::assertNotNull($again);
        self::assertTrue($id->equals($again));
        self::assertTrue($id->equals(ZimbabweNationalRegistrationNumber::parse(ZimbabweNationalRegistrationNumber::compact('63-123456B78'))));
        self::assertFalse($id->equals($id->value()));
        self::assertSame('"63123456B78"', json_encode($id, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES));
    }

    #[DataProvider('worked')]
    public function testWorkedExamples(string $value, ?ErrorKind $expected): void
    {
        $this->expect($value, $expected);
        self::assertSame($expected === null, ZimbabweNationalRegistrationNumber::isValid($value));
        if ($expected === null) {
            self::assertSame(ZimbabweNationalRegistrationNumber::compact($value), ZimbabweNationalRegistrationNumber::parse($value)->value());
        } else {
            try {
                ZimbabweNationalRegistrationNumber::parse($value);
                self::fail('parse accepted an invalid value');
            } catch (IdentifierException $e) {
                self::assertSame($expected, $e->kind());
            }
            self::assertNull(ZimbabweNationalRegistrationNumber::tryParse($value));
        }
    }

    #[DataProvider('worked')]
    public function testCompactIsIdempotent(string $value, ?ErrorKind $expected): void
    {
        $once = ZimbabweNationalRegistrationNumber::compact($value);
        self::assertSame($once, ZimbabweNationalRegistrationNumber::compact($once));
        $this->expect($once, $expected);
    }

    public function testValidationIsTotal(): void
    {
        $chars = preg_split('//u', '63-123456B78', -1, PREG_SPLIT_NO_EMPTY);
        self::assertIsArray($chars);
        $n = count($chars);
        $values = [];
        for ($i = 0; $i < $n; $i++) {
            foreach (['é', '€', '𝟘', "\0", 'a', 'Z', '-', ' '] as $replacement) {
                $copy = $chars;
                $copy[$i] = $replacement;
                $values[] = implode('', $copy);
            }
        }
        for ($i = 0; $i + 1 < $n; $i++) {
            foreach (['é', 'ß', 'Ñ', '𝟘'] as $replacement) {
                $values[] = implode('', array_slice($chars, 0, $i)) . $replacement . implode('', array_slice($chars, $i + 2));
            }
        }
        for ($k = 0; $k < 40; $k++) {
            foreach (['0', '9', 'A', 'é', '€', '§'] as $c) {
                $values[] = str_repeat($c, $k);
            }
        }
        // Invalid UTF-8 is a PHP string too.
        $values[] = "\xff\xfe";
        foreach ($values as $value) {
            $result = ZimbabweNationalRegistrationNumber::validate($value);
            self::assertSame($result === null, ZimbabweNationalRegistrationNumber::isValid($value));
            $once = ZimbabweNationalRegistrationNumber::compact($value);
            self::assertSame($once, ZimbabweNationalRegistrationNumber::compact($once));
            self::assertSame($result, ZimbabweNationalRegistrationNumber::validate($once));
        }
    }

    public function testErrorsNameTheRuleAndNeverEchoTheInput(): void
    {
        $this->expect('§3-123456B78', ErrorKind::Characters);
        try {
            ZimbabweNationalRegistrationNumber::parse('§3-123456B78');
            self::fail('parse accepted an invalid value');
        } catch (IdentifierException $e) {
            self::assertSame(ErrorKind::Characters, $e->kind());
            self::assertSame(ErrorKind::Characters->description(), $e->getMessage());
            self::assertStringNotContainsString('§', $e->getMessage());
        }
        self::assertSame('the check digit or check letter does not match', ErrorKind::Checksum->description());
        self::assertSame(
            [ErrorKind::Characters, ErrorKind::Length, ErrorKind::Checksum, ErrorKind::Date, ErrorKind::Structure],
            ErrorKind::cases(),
        );
        foreach (ErrorKind::cases() as $kind) {
            self::assertSame($kind->name, $kind->value);
        }
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    public function testCoversWorkedCases(): void
    {
        $this->expect('63123456B7', ErrorKind::Length);
        $this->expect('63123456778', ErrorKind::Structure);
        $this->expect('63-123456C78', ErrorKind::Checksum);
        $this->expect('70-128273H70', null);
        $this->expect('70-1282730L70', null);
        $this->expect('08-123456S08', null);
    }
}
