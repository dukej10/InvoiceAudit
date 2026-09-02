package co.com.credit.api.exception;

import co.com.credit.api.Constants;
import co.com.credit.api.dto.StructResponse;
import co.com.credit.model.credit.exception.BusinessException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

@Component
@Order(-2)
public class GlobalErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

    private final Map<Class<? extends Throwable>,
            BiFunction<Throwable, String, Mono<ServerResponse>>> exceptionHandlers;

    public GlobalErrorWebExceptionHandler(
            ErrorAttributes errorAttributes,
            WebProperties webProperties,
            ApplicationContext applicationContext,
            ServerCodecConfigurer codecConfigurer) {

        super(errorAttributes, webProperties.getResources(), applicationContext);
        this.setMessageWriters(codecConfigurer.getWriters());
        this.setMessageReaders(codecConfigurer.getReaders());

        this.exceptionHandlers = Map.of(
                MissingParametersException.class,      this::handleMissingParams,
                ConstraintViolationException.class,    this::handleConstraintViolation,
                BusinessException.class, this::handleSpecific,
                InvalidParametersException.class, this::handleInvalidParameters
        );
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        Throwable error = getError(request);

        return exceptionHandlers.entrySet().stream()
                .filter(entry -> entry.getKey().isInstance(error))
                .findFirst()
                .map(entry -> entry.getValue().apply(error, messageId))
                .orElseGet(() -> handleGenericException(error, messageId));
    }

    private Mono<ServerResponse> handleMissingParams(Throwable t, String messageId) {
        MissingParametersException ex = (MissingParametersException) t;

        List<Map<String, String>> errors = ex.getMissingParameters().stream()
                .map(param -> Map.of(
                        "param", param,
                        "error", "es obligatorio"
                ))
                .toList();

        Map<String, Object> body = Map.of(
                "code", HttpStatus.BAD_REQUEST.value(),
                "message", "Error de validación: Parámetros faltantes",
                "errors", errors
        );

        return ServerResponse.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(StructResponse.structureRS(body,
                        HttpStatus.BAD_REQUEST.value(),
                        messageId));
    }

    private Mono<ServerResponse> handleConstraintViolation(Throwable t, String messageId) {
        ConstraintViolationException ex = (ConstraintViolationException) t;

        List<Map<String, String>> errors = ex.getConstraintViolations().stream()
                .map(violation -> {
                    String field = violation.getPropertyPath().toString();
                    int lastDot = field.lastIndexOf('.');
                    if (lastDot != -1) {
                        field = field.substring(lastDot + 1);
                    }
                    return Map.of(
                            "field", field,
                            "error", violation.getMessage()
                    );
                })
                .toList();

        Map<String, Object> body = Map.of(
                "code", HttpStatus.BAD_REQUEST.value(),
                "message", "Error de validación: Restricciones de datos",
                "errors", errors
        );

        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(StructResponse.structureRS(body,
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        messageId));
    }

    private Mono<ServerResponse> handleInvalidParameters(
            Throwable t,
            String messageId) {

        InvalidParametersException ex =
                (InvalidParametersException) t;

        Map<String, Object> body = Map.of(
                "code", HttpStatus.BAD_REQUEST.value(),
                "message", "Parámetros inválidos",
                "errors", ex.getInvalidParameters()
        );

        return ServerResponse.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                        StructResponse.structureRS(
                                body,
                                HttpStatus.BAD_REQUEST.value(),
                                messageId
                        )
                );
    }

    private Mono<ServerResponse> handleSpecific(Throwable ex, String messageId) {

        Map<String, Object> body = Map.of(
                "timestamp", new Date(),
                "code", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "message", "Error interno del servidor",
                "error", Optional.ofNullable(ex.getMessage()).orElse("Error desconocido")
        );

        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(StructResponse.structureRS(body,
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        messageId));
    }

    private Mono<ServerResponse> handleGenericException(Throwable ex, String messageId) {

        Map<String, Object> body = Map.of(
                "code", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "message", "Error interno del servidor",
                "error", Optional.ofNullable(ex.getMessage()).orElse("Error desconocido")
        );

        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(StructResponse.structureRS(body,
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        messageId));
    }
}