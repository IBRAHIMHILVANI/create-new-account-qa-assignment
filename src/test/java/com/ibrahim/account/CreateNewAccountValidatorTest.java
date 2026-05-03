package com.ibrahim.account;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CreateNewAccountValidatorTest {
    private CreateNewAccountValidator validator;
    private RegistrationForm validForm;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-05-03T10:00:00Z"), ZoneOffset.UTC);
        validator = new CreateNewAccountValidator(fixedClock);
        validForm = form("Ibrahim", "Hilvani", "ibrahim.hilvani@example.com", "03/05/2000", "Secure1!");
    }

    @AfterEach
    void tearDown() {
        validator = null;
        validForm = null;
    }

    @Test
    @DisplayName("Valid form submits successfully")
    void validFormPasses() {
        ValidationResult result = validator.validate(validForm);

        assertAll(
            () -> assertTrue(result.isValid()),
            () -> assertTrue(result.getErrors().isEmpty())
        );
    }

    @Nested
    @DisplayName("Name validation")
    class NameValidation {
        @Test
        @DisplayName("Blank first name is rejected")
        void blankFirstNameRejected() {
            ValidationResult result = validator.validate(withFirstName("   "));

            assertAll(
                () -> assertFalse(result.isValid()),
                () -> assertTrue(result.hasError(CreateNewAccountValidator.FIRST_NAME, CreateNewAccountValidator.REQUIRED))
            );
        }

        @Test
        @DisplayName("One-character first name fails lower boundary")
        void oneCharacterFirstNameRejected() {
            ValidationResult result = validator.validate(withFirstName("A"));

            assertTrue(result.hasError(CreateNewAccountValidator.FIRST_NAME, CreateNewAccountValidator.NAME_LENGTH));
        }

        @Test
        @DisplayName("Thirty-character first name passes upper boundary")
        void thirtyCharacterFirstNameAccepted() {
            ValidationResult result = validator.validate(withFirstName("A".repeat(30)));

            assertFalse(result.hasError(CreateNewAccountValidator.FIRST_NAME));
        }

        @Test
        @DisplayName("Thirty-one-character first name fails upper boundary")
        void thirtyOneCharacterFirstNameRejected() {
            ValidationResult result = validator.validate(withFirstName("A".repeat(31)));

            assertTrue(result.hasError(CreateNewAccountValidator.FIRST_NAME, CreateNewAccountValidator.NAME_LENGTH));
        }

        @Test
        @DisplayName("Script or numeric characters in name are rejected")
        void unsafeNameCharactersRejected() {
            ValidationResult result = validator.validate(withFirstName("<script>1</script>"));

            assertTrue(result.hasError(CreateNewAccountValidator.FIRST_NAME, CreateNewAccountValidator.NAME_CHARACTERS));
        }

        @Test
        @DisplayName("Hyphen and apostrophe are accepted for real names")
        void nameWithHyphenAndApostropheAccepted() {
            RegistrationForm form = new RegistrationForm(
                "Anne-Marie",
                "O'Neil",
                validForm.email(),
                validForm.dateOfBirth(),
                validForm.password(),
                validForm.confirmPassword()
            );

            ValidationResult result = validator.validate(form);

            assertAll(
                () -> assertFalse(result.hasError(CreateNewAccountValidator.FIRST_NAME)),
                () -> assertFalse(result.hasError(CreateNewAccountValidator.LAST_NAME))
            );
        }
    }

    @Nested
    @DisplayName("E-mail validation")
    class EmailValidation {
        @Test
        @DisplayName("Missing @ symbol is rejected")
        void emailWithoutAtRejected() {
            ValidationResult result = validator.validate(withEmail("ibrahim.example.com"));

            assertTrue(result.hasError(CreateNewAccountValidator.EMAIL, CreateNewAccountValidator.EMAIL_FORMAT));
        }

        @Test
        @DisplayName("Consecutive dots are rejected")
        void emailWithConsecutiveDotsRejected() {
            ValidationResult result = validator.validate(withEmail("ibrahim..hilvani@example.com"));

            assertTrue(result.hasError(CreateNewAccountValidator.EMAIL, CreateNewAccountValidator.EMAIL_FORMAT));
        }

        @Test
        @DisplayName("Domain label starting with hyphen is rejected")
        void emailWithBadDomainLabelRejected() {
            ValidationResult result = validator.validate(withEmail("ibrahim@-example.com"));

            assertTrue(result.hasError(CreateNewAccountValidator.EMAIL, CreateNewAccountValidator.EMAIL_FORMAT));
        }

        @Test
        @DisplayName("Valid plus-address e-mail is accepted")
        void plusAddressEmailAccepted() {
            ValidationResult result = validator.validate(withEmail("ibrahim.qa+test@example.co"));

            assertFalse(result.hasError(CreateNewAccountValidator.EMAIL));
        }
    }

    @Nested
    @DisplayName("Date of birth validation")
    class DateOfBirthValidation {
        @Test
        @DisplayName("Date must use dd/MM/yyyy format")
        void wrongDateFormatRejected() {
            ValidationResult result = validator.validate(withDateOfBirth("2000-05-03"));

            assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.DOB_FORMAT));
        }

        @Test
        @DisplayName("Invalid calendar date is rejected")
        void invalidCalendarDateRejected() {
            ValidationResult result = validator.validate(withDateOfBirth("31/04/2000"));

            assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.DOB_FORMAT));
        }

        @Test
        @DisplayName("Future date is rejected")
        void futureDateRejected() {
            ValidationResult result = validator.validate(withDateOfBirth("04/05/2026"));

            assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.DOB_FUTURE));
        }

        @Test
        @DisplayName("Exactly 13 years old is accepted")
        void exactlyThirteenAccepted() {
            ValidationResult result = validator.validate(withDateOfBirth("03/05/2013"));

            assertFalse(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH));
        }

        @Test
        @DisplayName("One day younger than 13 is rejected")
        void oneDayYoungerThanThirteenRejected() {
            ValidationResult result = validator.validate(withDateOfBirth("04/05/2013"));

            assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.DOB_MIN_AGE));
        }

        @Test
        @DisplayName("Exactly 120 years old is accepted")
        void exactlyOneHundredTwentyAccepted() {
            ValidationResult result = validator.validate(withDateOfBirth("03/05/1906"));

            assertFalse(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH));
        }

        @Test
        @DisplayName("Older than 120 years is rejected")
        void olderThanOneHundredTwentyRejected() {
            ValidationResult result = validator.validate(withDateOfBirth("02/05/1906"));

            assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.DOB_MAX_AGE));
        }
    }

    @Nested
    @DisplayName("Password validation")
    class PasswordValidation {
        @Test
        @DisplayName("Password shorter than 8 characters is rejected")
        void shortPasswordRejected() {
            ValidationResult result = validator.validate(withPassword("A1!a"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_LENGTH));
        }

        @Test
        @DisplayName("Password longer than 64 characters is rejected")
        void longPasswordRejected() {
            ValidationResult result = validator.validate(withPassword("A1!" + "a".repeat(62)));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_LENGTH));
        }

        @Test
        @DisplayName("Missing uppercase letter is rejected")
        void missingUppercaseRejected() {
            ValidationResult result = validator.validate(withPassword("secure1!"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_UPPERCASE));
        }

        @Test
        @DisplayName("Missing lowercase letter is rejected")
        void missingLowercaseRejected() {
            ValidationResult result = validator.validate(withPassword("SECURE1!"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_LOWERCASE));
        }

        @Test
        @DisplayName("Missing digit is rejected")
        void missingDigitRejected() {
            ValidationResult result = validator.validate(withPassword("Secure!!"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_DIGIT));
        }

        @Test
        @DisplayName("Missing special character is rejected")
        void missingSpecialCharacterRejected() {
            ValidationResult result = validator.validate(withPassword("Secure11"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_SPECIAL));
        }

        @Test
        @DisplayName("Whitespace in password is rejected")
        void passwordWithWhitespaceRejected() {
            ValidationResult result = validator.validate(withPassword("Secure 1!"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_SPACES));
        }

        @Test
        @DisplayName("Password containing personal data is rejected")
        void passwordContainingPersonalDataRejected() {
            ValidationResult result = validator.validate(withPassword("Ibrahim1!"));

            assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.PASSWORD_PERSONAL));
        }
    }

    @Nested
    @DisplayName("Confirmation validation")
    class ConfirmationValidation {
        @Test
        @DisplayName("Blank confirmation password is rejected")
        void blankConfirmationRejected() {
            ValidationResult result = validator.validate(withConfirmPassword(""));

            assertTrue(result.hasError(CreateNewAccountValidator.CONFIRM_PASSWORD, CreateNewAccountValidator.REQUIRED));
        }

        @Test
        @DisplayName("Mismatched confirmation password is rejected")
        void mismatchedConfirmationRejected() {
            ValidationResult result = validator.validate(withConfirmPassword("Different1!"));

            assertTrue(result.hasError(CreateNewAccountValidator.CONFIRM_PASSWORD, CreateNewAccountValidator.CONFIRM_MATCH));
        }
    }

    @Test
    @DisplayName("Null form returns required errors for every field")
    void nullFormReturnsRequiredErrors() {
        ValidationResult result = validator.validate(null);

        assertAll(
            () -> assertFalse(result.isValid()),
            () -> assertEquals(6, result.getErrors().size()),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.FIRST_NAME, CreateNewAccountValidator.REQUIRED)),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.LAST_NAME, CreateNewAccountValidator.REQUIRED)),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.EMAIL, CreateNewAccountValidator.REQUIRED)),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.DATE_OF_BIRTH, CreateNewAccountValidator.REQUIRED)),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.PASSWORD, CreateNewAccountValidator.REQUIRED)),
            () -> assertTrue(result.hasError(CreateNewAccountValidator.CONFIRM_PASSWORD, CreateNewAccountValidator.REQUIRED))
        );
    }

    private RegistrationForm form(String firstName, String lastName, String email, String dateOfBirth, String password) {
        return new RegistrationForm(firstName, lastName, email, dateOfBirth, password, password);
    }

    private RegistrationForm withFirstName(String firstName) {
        return new RegistrationForm(
            firstName,
            validForm.lastName(),
            validForm.email(),
            validForm.dateOfBirth(),
            validForm.password(),
            validForm.confirmPassword()
        );
    }

    private RegistrationForm withEmail(String email) {
        return new RegistrationForm(
            validForm.firstName(),
            validForm.lastName(),
            email,
            validForm.dateOfBirth(),
            validForm.password(),
            validForm.confirmPassword()
        );
    }

    private RegistrationForm withDateOfBirth(String dateOfBirth) {
        return new RegistrationForm(
            validForm.firstName(),
            validForm.lastName(),
            validForm.email(),
            dateOfBirth,
            validForm.password(),
            validForm.confirmPassword()
        );
    }

    private RegistrationForm withPassword(String password) {
        return new RegistrationForm(
            validForm.firstName(),
            validForm.lastName(),
            validForm.email(),
            validForm.dateOfBirth(),
            password,
            password
        );
    }

    private RegistrationForm withConfirmPassword(String confirmPassword) {
        return new RegistrationForm(
            validForm.firstName(),
            validForm.lastName(),
            validForm.email(),
            validForm.dateOfBirth(),
            validForm.password(),
            confirmPassword
        );
    }
}

