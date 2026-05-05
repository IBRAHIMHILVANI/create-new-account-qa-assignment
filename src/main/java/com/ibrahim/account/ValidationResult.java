package com.ibrahim.account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationResult {
    private final Map<String, List<String>> errors = new LinkedHashMap<>();

    public boolean isValid() {
        return errors.isEmpty();
    }

    public Map<String, List<String>> getErrors() {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        errors.forEach((field, messages) -> copy.put(field, List.copyOf(messages)));
        return Collections.unmodifiableMap(copy);
    }

    public List<String> getErrorsFor(String field) {
        return errors.containsKey(field) ? List.copyOf(errors.get(field)) : List.of();
    }

    public boolean hasError(String field) {
        return errors.containsKey(field);
    }

    public boolean hasError(String field, String message) {
        return errors.getOrDefault(field, List.of()).contains(message);
    }

    void addError(String field, String message) {
        errors.computeIfAbsent(field, key -> new ArrayList<>()).add(message);
    }
}

