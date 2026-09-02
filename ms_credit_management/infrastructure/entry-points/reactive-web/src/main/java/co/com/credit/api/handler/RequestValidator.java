package co.com.credit.api.handler;

import co.com.credit.api.exception.InvalidParametersException;
import co.com.credit.api.exception.MissingParametersException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RequestValidator {

    private final Validator validator;

    public Mono<ServerRequest> requireHeaders(
            ServerRequest request,
            Map<String, String> requiredHeaders) {

        Set<String> invalidHeaders = requiredHeaders.entrySet().stream()
                .filter(entry -> isInvalid(
                        request.headers().firstHeader(entry.getKey()),
                        entry.getValue()
                ))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return invalidHeaders.isEmpty()
                ? Mono.just(request)
                : Mono.error(new MissingParametersException(invalidHeaders));
    }

    public Mono<ServerRequest> requirePathVariables(
            ServerRequest request,
            Collection<String> requiredPathVars) {

        Set<String> missing = requiredPathVars.stream()
                .filter(v -> {
                    try {
                        request.pathVariable(v);
                        return false;
                    } catch (IllegalArgumentException ex) {
                        return true;
                    }
                })
                .collect(Collectors.toSet());

        return missing.isEmpty()
                ? Mono.just(request)
                : Mono.error(new MissingParametersException(missing));
    }

    public Mono<ServerRequest> requireQueryParams(
            ServerRequest request,
            Map<String, String> requiredParams) {

        Set<String> invalidParams = requiredParams.entrySet().stream()
                .filter(entry -> isInvalid(
                        request.queryParam(entry.getKey()).orElse(null),
                        entry.getValue()
                ))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return invalidParams.isEmpty()
                ? Mono.just(request)
                : Mono.error(new MissingParametersException(invalidParams));
    }

    public Mono<ServerRequest> validateOptionalQueryParams(
            ServerRequest request,
            Map<String, String> optionalParams) {

        Set<String> invalidParams = optionalParams.entrySet().stream()
                .filter(entry -> {
                    String value = request.queryParam(entry.getKey()).orElse(null);

                    return value != null && isInvalid(value, entry.getValue());
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        if (!invalidParams.isEmpty()) {
            return Mono.error(
                    new InvalidParametersException(invalidParams)
            );
        }

        return Mono.just(request);
    }

    public <T> Mono<T> validateDto(T dto, Class<?>... groups) {

        Set<ConstraintViolation<T>> violations =
                validator.validate(dto, groups);

        return violations.isEmpty()
                ? Mono.just(dto)
                : Mono.error(new ConstraintViolationException(
                "Error de validación en los campos",
                violations
        ));
    }

    public <T> Mono<T> validateDto(T dto) {
        return validateDto(dto, new Class<?>[0]);
    }

    private boolean isInvalid(String value, String regex) {
        if (value == null || value.isBlank()) {
            return true;
        }

        return !regex.isBlank() && !value.matches(regex);
    }
}