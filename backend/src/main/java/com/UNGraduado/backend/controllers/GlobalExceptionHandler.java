package com.UNGraduado.backend.controllers;

import com.UNGraduado.backend.datastructures.InvalidPrerrequisitoReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidPrerrequisitoReferenceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleInvalidPrerequisiteReference(InvalidPrerrequisitoReferenceException exception) {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", exception.getMessage());
        response.put("referenciasInvalidas", exception.getInvalidReferences());
        return response;
    }
}