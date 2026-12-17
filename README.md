# National Registration Number (Zimbabwe)

Validate the **National Registration Number** of **Zimbabwe** across
15 programming languages, backed by a single language-neutral specification.

## At a glance

| | |
|---|---|
| Country | Zimbabwe, ISO 3166 code `ZW` |
| Identifier | National Registration Number |
| Native name | National Registration Number |
| Example | `63-123456B78` (compact form `63123456B78`) |
| Check digit | yes, verified by every package |
| Error kinds reported | `Characters`, `Length`, `Structure`, `Checksum` |

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

**Where to find it:** Printed on the Zimbabwean national identity card (metal or plastic) and birth certificate, and on the voters' roll.

## Format and validation rules

**Format:** Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

**Rules:** Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

Validation is not verification: a valid value is well formed, not proof that the identifier was
issued or belongs to a particular person.

## Specification

- [Language-neutral specification](../specifications/zimbabwe-national-registration-number-with-specifications/spec/index.md)
- [Algorithm (pseudocode)](../specifications/zimbabwe-national-registration-number-with-specifications/spec/algorithm.md)
- [Test vectors (JSON)](../specifications/zimbabwe-national-registration-number-with-specifications/test-vectors.json)
- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

## Implementations

Every package is standalone, has zero runtime dependencies, and agrees with the Rust reference
crate on every input:

| Language | Package | Documentation | Package spec |
|---|---|---|---|
| C | [`zimbabwe-national-registration-number-c`](zimbabwe-national-registration-number-c/) | [README](zimbabwe-national-registration-number-c/README.md) | [spec](zimbabwe-national-registration-number-c/spec/index.md) |
| C++ | [`zimbabwe-national-registration-number-cpp`](zimbabwe-national-registration-number-cpp/) | [README](zimbabwe-national-registration-number-cpp/README.md) | [spec](zimbabwe-national-registration-number-cpp/spec/index.md) |
| C# | [`zimbabwe-national-registration-number-csharp`](zimbabwe-national-registration-number-csharp/) | [README](zimbabwe-national-registration-number-csharp/README.md) | [spec](zimbabwe-national-registration-number-csharp/spec/index.md) |
| Elixir | [`zimbabwe-national-registration-number-elixir`](zimbabwe-national-registration-number-elixir/) | [README](zimbabwe-national-registration-number-elixir/README.md) | [spec](zimbabwe-national-registration-number-elixir/spec/index.md) |
| Go | [`zimbabwe-national-registration-number-go`](zimbabwe-national-registration-number-go/) | [README](zimbabwe-national-registration-number-go/README.md) | [spec](zimbabwe-national-registration-number-go/spec/index.md) |
| Java | [`zimbabwe-national-registration-number-java`](zimbabwe-national-registration-number-java/) | [README](zimbabwe-national-registration-number-java/README.md) | [spec](zimbabwe-national-registration-number-java/spec/index.md) |
| JavaScript | [`zimbabwe-national-registration-number-javascript`](zimbabwe-national-registration-number-javascript/) | [README](zimbabwe-national-registration-number-javascript/README.md) | [spec](zimbabwe-national-registration-number-javascript/spec/index.md) |
| Kotlin | [`zimbabwe-national-registration-number-kotlin`](zimbabwe-national-registration-number-kotlin/) | [README](zimbabwe-national-registration-number-kotlin/README.md) | [spec](zimbabwe-national-registration-number-kotlin/spec/index.md) |
| PHP | [`zimbabwe-national-registration-number-php`](zimbabwe-national-registration-number-php/) | [README](zimbabwe-national-registration-number-php/README.md) | [spec](zimbabwe-national-registration-number-php/spec/index.md) |
| Python | [`zimbabwe-national-registration-number-python`](zimbabwe-national-registration-number-python/) | [README](zimbabwe-national-registration-number-python/README.md) | [spec](zimbabwe-national-registration-number-python/spec/index.md) |
| Ruby | [`zimbabwe-national-registration-number-ruby`](zimbabwe-national-registration-number-ruby/) | [README](zimbabwe-national-registration-number-ruby/README.md) | [spec](zimbabwe-national-registration-number-ruby/spec/index.md) |
| Rust | [`zimbabwe-national-registration-number-rust`](zimbabwe-national-registration-number-rust/) | [README](zimbabwe-national-registration-number-rust/README.md) | [spec](zimbabwe-national-registration-number-rust/spec/index.md) |
| Swift | [`zimbabwe-national-registration-number-swift`](zimbabwe-national-registration-number-swift/) | [README](zimbabwe-national-registration-number-swift/README.md) | [spec](zimbabwe-national-registration-number-swift/spec/index.md) |
| TypeScript | [`zimbabwe-national-registration-number-typescript`](zimbabwe-national-registration-number-typescript/) | [README](zimbabwe-national-registration-number-typescript/README.md) | [spec](zimbabwe-national-registration-number-typescript/spec/index.md) |
| Zig | [`zimbabwe-national-registration-number-zig`](zimbabwe-national-registration-number-zig/) | [README](zimbabwe-national-registration-number-zig/README.md) | [spec](zimbabwe-national-registration-number-zig/spec/index.md) |

## Privacy and security

A national identifier is personal data. Validate it at the point of entry, store it only where
needed, and keep it out of logs, URLs, analytics, and error messages. None of these packages log,
store, or transmit input, and their errors carry no part of the rejected value.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](../LICENSE.md).
