package be.charleshornick.supra.facade.rest;

import be.charleshornick.supra.chargen.fault.CharacterAlreadyExistsException;
import be.charleshornick.supra.chargen.fault.InvalidCharacterNameException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates the exceptions of the application for every controller. It never sees what happens outside an HTTP request. */
@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler
    ResponseEntity<String> handle(final CharacterAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler
    ResponseEntity<String> handle(final InvalidCharacterNameException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
