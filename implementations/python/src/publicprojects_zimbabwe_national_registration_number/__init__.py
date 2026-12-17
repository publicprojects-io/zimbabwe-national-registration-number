"""
Validate the National Registration Number of Zimbabwe (National Registration Number).

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six-
or seven-digit serial, a check letter and a two-digit district code. The check letter is the office
code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
Registrar-General does not publish it; it is reconstructed from issued numbers.

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six-
or seven-digit serial, a check letter and a two-digit district code. The check letter is the office
code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A,
and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from
issued numbers, so a checksum failure deserves a second look.

The rules are tried in order and the first one broken is reported:

- ``CHARACTERS``: a character outside the identifier's alphabet, such as a letter where only digits
  belong, a lower-case letter, or a symbol.
- ``LENGTH``: too few or too many characters once separators are removed.
- ``STRUCTURE``: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a
  region code that does not exist, or a serial that is never issued.
- ``CHECKSUM``: the check digit or check letter does not match the rest of the number, which usually
  means a typing mistake.

Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
that passes is well formed; it does not prove that the identifier was issued.

Example::

    from publicprojects_zimbabwe_national_registration_number import (
        ZimbabweNationalRegistrationNumber,
        validate,
    )

    validate("63-123456B78")  # None
    number = ZimbabweNationalRegistrationNumber.parse("63-123456B78")
    number.value  # "63123456B78"

This package is the Python twin of the Rust crate zimbabwe-national-registration-number: same rules,
same error kinds, same worked examples. The contract is in spec/index.md.
"""

from __future__ import annotations

import enum
import functools
from typing import final

__all__ = [
    "ErrorKind",
    "IdentifierError",
    "ZimbabweNationalRegistrationNumber",
    "compact",
    "is_valid",
    "validate",
]

__version__ = "0.1.0"


class ErrorKind(enum.Enum):
    """
    Why an identifier failed validation: which rule it broke.

    :func:`validate` reports the first rule broken. The members are the same in every
    identifier package of this family, and match the Rust crates' ``Error`` variants; a
    member's value is the Rust variant name. A member carries no part of the rejected input,
    so it is safe to log.
    """

    #: Characters that cannot appear in this identifier. For this identifier: a character outside
    #: the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or
    #: a symbol.
    CHARACTERS = "Characters"

    #: The wrong number of characters. For this identifier: too few or too many characters once
    #: separators are removed.
    LENGTH = "Length"

    #: The check digit or check letter does not match. For this identifier: the check digit or check
    #: letter does not match the rest of the number, which usually means a typing mistake.
    CHECKSUM = "Checksum"

    #: An embedded date of birth that is not a real calendar date. Never reported by this
    #: identifier; it exists so that every identifier package has the same error kinds.
    DATE = "Date"

    #: Another structural rule of the scheme (an unassigned prefix, a reserved block, an impossible
    #: serial). For this identifier: a rule of the scheme is broken, such as an unassigned prefix, a
    #: reserved block, a region code that does not exist, or a serial that is never issued.
    STRUCTURE = "Structure"

    @property
    def description(self) -> str:
        """
        A short lower-case description of the rule, the same text as the Rust crate's
        ``Display``. It never contains any part of the input.
        """
        return _DESCRIPTIONS[self]


_DESCRIPTIONS: dict[ErrorKind, str] = {
    ErrorKind.CHARACTERS: "characters that cannot appear in this identifier",
    ErrorKind.LENGTH: "the wrong number of characters",
    ErrorKind.CHECKSUM: "the check digit or check letter does not match",
    ErrorKind.DATE: "an embedded date that is not a real calendar date",
    ErrorKind.STRUCTURE: "a structural rule of the scheme is broken",
}


class IdentifierError(ValueError):
    """
    Raised by :meth:`ZimbabweNationalRegistrationNumber.parse` for a value that :func:`validate`
    rejects.

    Its :attr:`kind` names the rule broken and its message is that rule's
    :attr:`ErrorKind.description`; neither contains any part of the input, so it is safe to log.
    """

    kind: ErrorKind
    """The rule the value broke."""

    def __init__(self, kind: ErrorKind) -> None:
        super().__init__(kind.description)
        self.kind = kind

    def __reduce__(self) -> tuple[type[IdentifierError], tuple[ErrorKind]]:
        return (IdentifierError, (self.kind,))


def _require_str(value: object) -> None:
    """Raise TypeError for a value that is not a string, without echoing the value."""
    if not isinstance(value, str):
        raise TypeError(f"expected str, got {type(value).__name__}")


def validate(value: str) -> ErrorKind | None:
    """
    Validate a National Registration Number (Zimbabwe). The value is first reduced to its compact
    form; the rules then run in order and the first one broken is returned.

    Returns None when every rule passes. A passing value is well formed; it is not proof that
    the identifier was issued.

    :raises TypeError: if ``value`` is not a ``str``.
    """
    _require_str(value)
    # Separators are removed first, then the identifier's own rules run on what remains.
    return _validate_compact(_compact_unchecked(value))


def is_valid(value: str) -> bool:
    """
    True when :func:`validate` accepts the identifier.

    :raises TypeError: if ``value`` is not a ``str``.
    """
    return validate(value) is None


def compact(value: str) -> str:
    """
    The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.

    :func:`validate` calls this first, and :class:`ZimbabweNationalRegistrationNumber` stores its
    result. It never fails on a string: validation, not normalization, decides whether a value is
    acceptable. Applying it twice gives the same result as applying it once.

    :raises TypeError: if ``value`` is not a ``str``.
    """
    _require_str(value)
    return _compact_unchecked(value)


@final
@functools.total_ordering
class ZimbabweNationalRegistrationNumber:
    """
    A National Registration Number (Zimbabwe) that has passed validate, held in its compact form.

    Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
    six- or seven-digit serial, a check letter and a two-digit district code. The check letter is
    the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY
    (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
    reconstructed from issued numbers, so a checksum failure deserves a second look.

    Constructing one validates first (``ZimbabweNationalRegistrationNumber(value)`` and
    :meth:`parse` raise :class:`IdentifierError`; :meth:`try_parse` returns None), so holding one
    proves the value is well formed. Instances are immutable. Equality, hashing and ordering use the
    compact form, so two spellings of the same identifier are equal.
    """

    __slots__ = ("_value",)

    _value: str

    def __init__(self, value: str) -> None:
        """
        Validate ``value`` and keep its compact form.

        :raises IdentifierError: naming the first rule broken.
        :raises TypeError: if ``value`` is not a ``str``.
        """
        kind = validate(value)
        if kind is not None:
            raise IdentifierError(kind)
        object.__setattr__(self, "_value", _compact_unchecked(value))

    @classmethod
    def parse(cls, value: str) -> ZimbabweNationalRegistrationNumber:
        """
        Validate the identifier and keep its compact form.

        :raises IdentifierError: naming the first rule broken.
        :raises TypeError: if ``value`` is not a ``str``.
        """
        return cls(value)

    @classmethod
    def try_parse(cls, value: str) -> ZimbabweNationalRegistrationNumber | None:
        """
        Like :meth:`parse`, but return None instead of raising for an invalid value.

        :raises TypeError: if ``value`` is not a ``str``.
        """
        return cls(value) if is_valid(value) else None

    @property
    def value(self) -> str:
        """The identifier in its compact form."""
        return self._value

    def __str__(self) -> str:
        """The compact form, without separators."""
        return self._value

    def __repr__(self) -> str:
        return f"ZimbabweNationalRegistrationNumber({self._value!r})"

    def __eq__(self, other: object) -> bool:
        """True when both hold the same compact form."""
        if not isinstance(other, ZimbabweNationalRegistrationNumber):
            return NotImplemented
        return self._value == other._value

    def __lt__(self, other: object) -> bool:
        """Orders by the compact form."""
        if not isinstance(other, ZimbabweNationalRegistrationNumber):
            return NotImplemented
        return self._value < other._value

    def __hash__(self) -> int:
        return hash(self._value)

    def __setattr__(self, name: str, value: object) -> None:
        raise AttributeError("ZimbabweNationalRegistrationNumber is immutable")

    def __delattr__(self, name: str) -> None:
        raise AttributeError("ZimbabweNationalRegistrationNumber is immutable")

    def __reduce__(self) -> tuple[type[ZimbabweNationalRegistrationNumber], tuple[str]]:
        return (ZimbabweNationalRegistrationNumber, (self._value,))


# ---------------------------------------------------------------------------------------------
# The validator. It receives the compact form and applies the scheme's rules in order,
# returning the first rule broken, or None when every rule passes. It returns exactly what the
# Rust crate's validator returns for the same input.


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


def _compact_unchecked(value: str) -> str:
    """Separators removed; see compact."""
    return _strip_separators(value)


# ---------------------------------------------------------------------------------------------
# Private helpers. Each identifier package carries its own copy of the helpers it uses, so the
# packages share no code and have no dependencies.


def _strip_separators(value: str) -> str:
    """The identifier with its separators (space, dot, dash, slash) removed; nothing else is
    touched."""
    return "".join(c for c in value if c not in " .-/")


def _is_digits(s: str) -> bool:
    """True when ``s`` is non-empty and every character is an ASCII digit."""
    return s != "" and all("0" <= c <= "9" for c in s)


def _is_upper_alnum(s: str) -> bool:
    """True when ``s`` is non-empty and every character is an ASCII digit or upper-case
    letter."""
    return s != "" and all("0" <= c <= "9" or "A" <= c <= "Z" for c in s)


def _modulo(digits: str, n: int) -> int:
    """``digits`` (an all-digit string) modulo ``n``, digit by digit, as the Rust twin
    computes it."""
    r = 0
    for c in digits:
        r = (r * 10 + (ord(c) - 48)) % n
    return r
