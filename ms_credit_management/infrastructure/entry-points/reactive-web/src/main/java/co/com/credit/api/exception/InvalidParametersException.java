package co.com.credit.api.exception;

import java.util.Set;

public class InvalidParametersException extends RuntimeException {

    private final Set<String> invalidParameters;

    public InvalidParametersException(Set<String> invalidParameters) {
        super("Parámetros inválidos");
        this.invalidParameters = Set.copyOf(invalidParameters);
    }

    public Set<String> getInvalidParameters() {
        return invalidParameters;
    }
}