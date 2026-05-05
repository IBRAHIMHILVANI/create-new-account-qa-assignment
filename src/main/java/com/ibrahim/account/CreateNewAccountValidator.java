package com.ibrahim.account;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CreateNewAccountValidator {
    public static final String FIRST_NAME = "firstName";
    public static final String LAST_NAME = "lastName";
    public static final String EMAIL = "email";
    public static final String DATE_OF_BIRTH = "dateOfBirth";
    public static final String PASSWORD = "password";
    public static final String CONFIRM_PASSWORD = "confirmPassword";

    public static final String REQUIRED = "This field is required.";
    public static final String NAME_LENGTH = "Name must be between 2 and 30 characters.";
    public static final String NAME_CHARACTERS = "Name can contain letters, spaces, hyphens, and apostrophes only.";
    public static final String EMAIL_FORMAT = "E-mail must be a valid address.";
    public static final String DOB_FORMAT = "Date of birth must use dd/MM/yyyy format.";
    public static final String DOB_FUTURE = "Date of birth cannot be in the future.";
    public static final String DOB_MIN_AGE = "User must be at least 13 years old.";
    public static final String DOB_MAX_AGE = "User age cannot be greater than 120 years.";
    public static final String PASSWORD_LENGTH = "Password must be between 8 and 64 characters.";
    public static final String PASSWORD_UPPERCASE = "Password must contain an uppercase letter.";
    public static final String PASSWORD_LOWERCASE = "Password must contain a lowercase letter.";
    public static final String PASSWORD_DIGIT = "Password must contain a digit.";
    public static final String PASSWORD_SPECIAL = "Password must contain a special character.";
    public static final String PASSWORD_SPACES = "Password cannot contain whitespace.";
    public static final String PASSWORD_PERSONAL = "Password cannot contain the first name, last name, or e-mail username.";
    public static final String CONFIRM_MATCH = "Password and confirmation password must match.";

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 30;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 64;
    private static final int MIN_AGE = 13;
    private static final int MAX_AGE = 120;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}][\\p{L} '\\-]*[\\p{L}]$|^[\\p{L}]{2}$");
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("\\d");
    private static final Pattern SPECIAL = Pattern.compile("[^A-Za-z0-9\\s]");
    private static final Pattern WHITESPACE = Pattern.compile("\\s");

    private static final DateTimeFormatter DOB_FORMATTER = DateTimeFormatter
        .ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT);

    private final Clock clock;

    public CreateNewAccountValidator() {
        this(Clock.systemDefaultZone());
    }

    public CreateNewAccountValidator(Clock clock) {
        this.clock = clock;
    }

    public ValidationResult validate(RegistrationForm form) {
        ValidationResult result = new ValidationResult();

        if (form == null) {
            addRequiredErrors(result);
            return result;
        }

        validateName(FIRST_NAME, form.firstName(), result);
        validateName(LAST_NAME, form.lastName(), result);
        validateEmail(form.email(), result);
        validateDateOfBirth(form.dateOfBirth(), result);
        validatePassword(form, result);
        validateConfirmPassword(form.password(), form.confirmPassword(), result);

        return result;
    }

    private void addRequiredErrors(ValidationResult result) {
        result.addError(FIRST_NAME, REQUIRED);
        result.addError(LAST_NAME, REQUIRED);
        result.addError(EMAIL, REQUIRED);
        result.addError(DATE_OF_BIRTH, REQUIRED);
        result.addError(PASSWORD, REQUIRED);
        result.addError(CONFIRM_PASSWORD, REQUIRED);
    }

    private void validateName(String field, String value, ValidationResult result) {
        String name = clean(value);
        if (name.isEmpty()) {
            result.addError(field, REQUIRED);
            return;
        }

        if (name.length() < MIN_NAME_LENGTH || name.length() > MAX_NAME_LENGTH) {
            result.addError(field, NAME_LENGTH);
        }

        if (!NAME_PATTERN.matcher(name).matches()) {
            result.addError(field, NAME_CHARACTERS);
        }
    }

    private void validateEmail(String value, ValidationResult result) {
        String email = clean(value);
        if (email.isEmpty()) {
            result.addError(EMAIL, REQUIRED);
            return;
        }

        if (email.length() > 254 || !EMAIL_PATTERN.matcher(email).matches() || email.contains("..")) {
            result.addError(EMAIL, EMAIL_FORMAT);
            return;
        }

        String[] parts = email.split("@", -1);
        if (parts.length != 2 || parts[0].startsWith(".") || parts[0].endsWith(".") || hasInvalidDomainLabel(parts[1])) {
            result.addError(EMAIL, EMAIL_FORMAT);
        }
    }

    private boolean hasInvalidDomainLabel(String domain) {
        String[] labels = domain.split("\\.", -1);
        for (String label : labels) {
            if (label.isEmpty() || label.startsWith("-") || label.endsWith("-")) {
                return true;
            }
        }
        return false;
    }

    private void validateDateOfBirth(String value, ValidationResult result) {
        String rawDate = clean(value);
        if (rawDate.isEmpty()) {
            result.addError(DATE_OF_BIRTH, REQUIRED);
            return;
        }

        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(rawDate, DOB_FORMATTER);
        } catch (DateTimeParseException error) {
            result.addError(DATE_OF_BIRTH, DOB_FORMAT);
            return;
        }

        LocalDate today = LocalDate.now(clock);
        if (dateOfBirth.isAfter(today)) {
            result.addError(DATE_OF_BIRTH, DOB_FUTURE);
            return;
        }

        if (dateOfBirth.isAfter(today.minusYears(MIN_AGE))) {
            result.addError(DATE_OF_BIRTH, DOB_MIN_AGE);
        }
        if (dateOfBirth.isBefore(today.minusYears(MAX_AGE))) {
            result.addError(DATE_OF_BIRTH, DOB_MAX_AGE);
        }
    }

    private void validatePassword(RegistrationForm form, ValidationResult result) {
        String password = valueOrEmpty(form.password());
        if (password.isEmpty()) {
            result.addError(PASSWORD, REQUIRED);
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            result.addError(PASSWORD, PASSWORD_LENGTH);
        }
        if (!UPPERCASE.matcher(password).find()) {
            result.addError(PASSWORD, PASSWORD_UPPERCASE);
        }
        if (!LOWERCASE.matcher(password).find()) {
            result.addError(PASSWORD, PASSWORD_LOWERCASE);
        }
        if (!DIGIT.matcher(password).find()) {
            result.addError(PASSWORD, PASSWORD_DIGIT);
        }
        if (!SPECIAL.matcher(password).find()) {
            result.addError(PASSWORD, PASSWORD_SPECIAL);
        }
        if (WHITESPACE.matcher(password).find()) {
            result.addError(PASSWORD, PASSWORD_SPACES);
        }
        if (containsPersonalData(password, form)) {
            result.addError(PASSWORD, PASSWORD_PERSONAL);
        }
    }

    private boolean containsPersonalData(String password, RegistrationForm form) {
        String normalizedPassword = password.toLowerCase(Locale.ROOT);
        return containsToken(normalizedPassword, form.firstName())
            || containsToken(normalizedPassword, form.lastName())
            || containsToken(normalizedPassword, emailUsername(form.email()));
    }

    private boolean containsToken(String normalizedPassword, String rawToken) {
        String token = clean(rawToken).toLowerCase(Locale.ROOT);
        return token.length() >= 3 && normalizedPassword.contains(token);
    }

    private String emailUsername(String email) {
        String cleanEmail = clean(email);
        int atIndex = cleanEmail.indexOf('@');
        return atIndex > 0 ? cleanEmail.substring(0, atIndex) : "";
    }

    private void validateConfirmPassword(String password, String confirmPassword, ValidationResult result) {
        String confirmation = valueOrEmpty(confirmPassword);
        if (confirmation.isEmpty()) {
            result.addError(CONFIRM_PASSWORD, REQUIRED);
            return;
        }

        if (!valueOrEmpty(password).equals(confirmation)) {
            result.addError(CONFIRM_PASSWORD, CONFIRM_MATCH);
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
