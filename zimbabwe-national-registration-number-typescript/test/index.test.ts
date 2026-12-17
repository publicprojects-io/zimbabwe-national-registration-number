import { describe, expect, test } from "vitest";

import { compact, ERROR_MESSAGES, IdentifierError, isValid, validate, ZimbabweNationalRegistrationNumber, type ValidationResult } from "../src/index.js";

/** Every worked example in spec/index.md, with its documented result. */
const WORKED: ReadonlyArray<readonly [string, ValidationResult]> = [
    ["63-123456B78", { valid: true }],
    ["63123456B7", { valid: false, error: "Length" }],
    ["63123456778", { valid: false, error: "Structure" }],
    ["63-123456C78", { valid: false, error: "Checksum" }],
    ["70-128273H70", { valid: true }],
    ["70-1282730L70", { valid: true }],
    ["08-123456S08", { valid: true }],
    ["§3-123456B78", { valid: false, error: "Characters" }],
];

describe("@publicprojects/zimbabwe-national-registration-number-with-typescript", () => {
    test("the documented example is valid, and every constructor agrees with validate", () => {
        expect(validate("63-123456B78")).toEqual({ valid: true });
        expect(isValid("63-123456B78")).toBe(true);
        const id = ZimbabweNationalRegistrationNumber.parse("63-123456B78");
        expect(id.value).toBe(compact("63-123456B78"));
        expect(id.value).toBe("63123456B78");
        expect(String(id)).toBe(id.value);
        expect(JSON.parse(JSON.stringify(id))).toBe(id.value);
        expect(ZimbabweNationalRegistrationNumber.tryParse("63-123456B78")?.equals(id)).toBe(true);
        expect(id.equals(id)).toBe(true);
        expect(id.equals(ZimbabweNationalRegistrationNumber.parse(compact("63-123456B78")))).toBe(true);
        expect(id.equals(null)).toBe(false);
        expect(id.equals(undefined)).toBe(false);
        expect(id.equals(id.value)).toBe(false);
        expect(id.equals({})).toBe(false);
    });

    test.each(WORKED)("worked example %j", (value, expected) => {
        expect(validate(value)).toEqual(expected);
        expect(isValid(value)).toBe(expected.valid);
        if (expected.valid) {
            expect(ZimbabweNationalRegistrationNumber.parse(value).value).toBe(compact(value));
        } else {
            expect(() => ZimbabweNationalRegistrationNumber.parse(value)).toThrow(IdentifierError);
            try {
                ZimbabweNationalRegistrationNumber.parse(value);
            } catch (error) {
                expect((error as IdentifierError).kind).toBe(expected.error);
            }
            expect(ZimbabweNationalRegistrationNumber.tryParse(value)).toBeUndefined();
        }
    });

    test("compact is idempotent, and validating a value or its compact form agrees", () => {
        for (const [value] of WORKED) {
            const once = compact(value);
            expect(compact(once)).toBe(once);
            expect(validate(once)).toEqual(validate(value));
        }
    });

    test("validation is total: no string throws", () => {
        const example = [..."63-123456B78"];
        for (let i = 0; i < example.length; i++) {
            for (const replacement of ["é", "€", "𝟘", "\u0000", "a", "Z", "-", " "]) {
                const chars = [...example];
                chars[i] = replacement;
                expect(() => validate(chars.join(""))).not.toThrow();
                expect(() => compact(chars.join(""))).not.toThrow();
            }
        }
        for (let i = 0; i + 1 < example.length; i++) {
            for (const replacement of ["é", "ß", "Ñ"]) {
                const chars = [...example];
                chars.splice(i, 2, replacement);
                expect(() => validate(chars.join(""))).not.toThrow();
            }
        }
        for (let n = 0; n < 40; n++) {
            for (const c of ["0", "9", "A", "é", "€", "§"]) {
                expect(() => validate(c.repeat(n))).not.toThrow();
            }
        }
        expect(() => validate("\ud800" + "63-123456B78")).not.toThrow();
    });

    test("errors name the rule and never echo the input", () => {
        const result = validate("§3-123456B78");
        expect(result).toEqual({ valid: false, error: "Characters" });
        expect(() => ZimbabweNationalRegistrationNumber.parse("§3-123456B78")).toThrow(IdentifierError);
        try {
            ZimbabweNationalRegistrationNumber.parse("§3-123456B78");
        } catch (error) {
            expect(error).toBeInstanceOf(IdentifierError);
            expect((error as IdentifierError).kind).toBe("Characters");
            expect((error as IdentifierError).message).toBe(ERROR_MESSAGES.Characters);
            expect((error as IdentifierError).message).not.toContain("§");
        }
        expect(ZimbabweNationalRegistrationNumber.tryParse("§3-123456B78")).toBeUndefined();
        expect(ERROR_MESSAGES.Checksum).toBe("the check digit or check letter does not match");
        expect(Object.isFrozen(ERROR_MESSAGES)).toBe(true);
    });

    test("a value that is not a string is a programming error", () => {
        expect(() => validate(42 as unknown as string)).toThrow(/^validate:/);
        expect(() => isValid(42 as unknown as string)).toThrow(/^isValid:/);
        expect(() => compact(null as unknown as string)).toThrow(/^compact:/);
        expect(() => ZimbabweNationalRegistrationNumber.parse(undefined as unknown as string)).toThrow(/^ZimbabweNationalRegistrationNumber\.parse:/);
        expect(() => ZimbabweNationalRegistrationNumber.tryParse(undefined as unknown as string)).toThrow(/^ZimbabweNationalRegistrationNumber\.tryParse:/);
    });
});

describe("@publicprojects/zimbabwe-national-registration-number-with-typescript: scheme-specific cases", () => {
    test("covers worked cases", () => {
        expect(validate("63123456B7")).toEqual({ valid: false, error: "Length" });
        expect(validate("63123456778")).toEqual({ valid: false, error: "Structure" });
        expect(validate("63-123456C78")).toEqual({ valid: false, error: "Checksum" });
        expect(validate("70-128273H70")).toEqual({ valid: true });
        expect(validate("70-1282730L70")).toEqual({ valid: true });
        expect(validate("08-123456S08")).toEqual({ valid: true });
    });
});
