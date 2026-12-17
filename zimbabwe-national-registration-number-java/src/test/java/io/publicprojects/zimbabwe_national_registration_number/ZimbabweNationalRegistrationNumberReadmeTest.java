// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
package io.publicprojects.zimbabwe_national_registration_number;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ZimbabweNationalRegistrationNumberReadmeTest {
    /** README: 1. Validate what the user typed */
    @Test
    void tutorial1() {
        String typed = "63-123456B78";
        if (ZimbabweNationalRegistrationNumber.validate(typed).isEmpty()) {
            // Accept the value.
        }
        assertTrue(ZimbabweNationalRegistrationNumber.isValid(typed));
    }

    /** README: 2. Tell the user what is wrong */
    @Test
    void tutorial2() {
        java.util.function.Function<ErrorKind, String> message = error -> switch (error) {
                case CHARACTERS -> "This number contains characters that are not allowed.";
                case LENGTH -> "This number has the wrong number of characters.";
                case CHECKSUM -> "This number looks mistyped: its check digit does not match.";
                case DATE -> "The date of birth in this number is not a real date.";
                case STRUCTURE -> "This number does not follow the issuing rules.";
        };

        Optional<ErrorKind> error = ZimbabweNationalRegistrationNumber.validate("\u00a73-123456B78");
        assertEquals("This number contains characters that are not allowed.", error.map(message).orElse(""));
    }

    /** README: 3. Keep the validated value */
    @Test
    void tutorial3() {
        ZimbabweNationalRegistrationNumber id = ZimbabweNationalRegistrationNumber.parse("63-123456B78");
        assertEquals("63123456B78", id.value());
        assertEquals("stored 11 characters", "stored " + id.value().length() + " characters");
    }

    /** README: 4. Normalize before storing */
    @Test
    void tutorial4() {
        assertEquals("63123456B78", ZimbabweNationalRegistrationNumber.compact("63-123456B78"));
    }

    /** README: 5. Check many values at once */
    @Test
    void tutorial5() {
        List<String> inputs = List.of("63-123456B78", "\u00a73-123456B78", "");
        List<String> accepted = inputs.stream().filter(ZimbabweNationalRegistrationNumber::isValid).toList();
        assertEquals(List.of("63-123456B78"), accepted);

        long problems = inputs.stream().map(ZimbabweNationalRegistrationNumber::validate).filter(Optional::isPresent).count();
        assertEquals(2, problems);
    }

    /** README: 6. Catch an invalid value */
    @Test
    void tutorial6() {
        IdentifierException thrown = assertThrows(IdentifierException.class, () -> ZimbabweNationalRegistrationNumber.parse("\u00a73-123456B78"));
        assertEquals(ErrorKind.CHARACTERS, thrown.kind());
        assertTrue(ZimbabweNationalRegistrationNumber.tryParse("\u00a73-123456B78").isEmpty());
    }
}
