package com.ecm.clot_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class InvalidFileException extends ResponseStatusException {

    public InvalidFileException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public InvalidFileException() {
        super(HttpStatus.BAD_REQUEST, "Invalid file provided");
    }
}
