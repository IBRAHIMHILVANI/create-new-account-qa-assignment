package com.ibrahim.account;

public record RegistrationForm(
    String firstName,
    String lastName,
    String email,
    String dateOfBirth,
    String password,
    String confirmPassword
) {
}

