package com.ecm.clot_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DuplicateResourceException extends ResponseStatusException {

    public DuplicateResourceException(String resourceName, String identifier) {
        super(HttpStatus.CONFLICT, String.format("%s already exists with identifier: %s", resourceName, identifier));
    }

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
