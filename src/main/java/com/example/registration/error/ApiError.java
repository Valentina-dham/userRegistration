package com.example.registration.error;

import java.util.Collections;
import java.util.Map;

/** Body of every error the API returns on purpose. */
public class ApiError {

    private final String message;
    private final Map<String, String> fieldErrors;

    public ApiError(String message) {
        this(message, Collections.<String, String>emptyMap());
    }

    public ApiError(String message, Map<String, String> fieldErrors) {
        this.message = message;
        this.fieldErrors = fieldErrors;
    }

    public String getMessage() {
        return message;
    }

    /** Field name to message, so the form can show each one beside its input. */
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
