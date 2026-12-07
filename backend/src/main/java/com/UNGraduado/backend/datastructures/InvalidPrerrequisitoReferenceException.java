package com.UNGraduado.backend.datastructures;

import java.util.Collections;
import java.util.List;

/**
 * Se lanza cuando una relacion de prerequisito referencia materias
 * que no se encuentran en la lista proporcionada al calculador.
 */
public class InvalidPrerrequisitoReferenceException extends RuntimeException {

    private final List<String> invalidReferences;

    public InvalidPrerrequisitoReferenceException(List<String> invalidReferences) {
        super(buildMessage(invalidReferences));
        this.invalidReferences = Collections.unmodifiableList(invalidReferences);
    }

    public List<String> getInvalidReferences() {
        return invalidReferences;
    }

    private static String buildMessage(List<String> invalidReferences) {
        return "Se encontraron prerequisitos con referencias invalidas: " + String.join("; ", invalidReferences);
    }
}