package co.com.credit.api.handler;

import co.com.credit.api.Constants;
import co.com.credit.api.dto.EventQueryParams;
import co.com.credit.api.dto.StructResponse;
import co.com.credit.api.dto.mapper.RQMapper;
import co.com.credit.usecase.audit.AuditUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import static co.com.credit.api.Constants.CLIENTID_PARAM;

@Component
@RequiredArgsConstructor
public class AuditHandler {

    private final AuditUseCase auditUseCase;
    private final RequestValidator validator;
    private final RQMapper rqMapper;


    private static final Map<String, String> STATE_PARAMS = Map.of(
            Constants.STATE_PARAM,
            Constants.STATE_REGEX
    );

    private static final Map<String, String> LIMIT_PARAMS = Map.of(
            Constants.AMOUNT_PARAM,
            Constants.AMOUNT_REGEX
    );


    private static final Map<String, String> EVENT_FILTER_PARAMS = Map.of(
            Constants.STATUS_PARAM,
            Constants.STATUS_REGEX,
            Constants.EVENTTYPE_PARAM,
            Constants.EVENTTYPE_REGEX
    );


    public Mono<ServerResponse> getEventsByClientId(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);


        return validator.requirePathVariables(request, Set.of(CLIENTID_PARAM))
                        .flatMap( req -> {
                            String clientId = request.pathVariable(CLIENTID_PARAM);
                            return auditUseCase.getAllByIdClient(clientId)
                                    .map(rqMapper::toDTO)
                                    .collectList()
                                    .flatMap(dto ->
                                            ServerResponse.ok()
                                                    .contentType(MediaType.APPLICATION_JSON)
                                                    .bodyValue(
                                                            StructResponse.structureRS(
                                                                    dto,
                                                                    HttpStatus.OK.value(),
                                                                    messageId
                                                            )
                                                    )
                                    );
                        });

    }

    public Mono<ServerResponse> getAllEvents(ServerRequest request) {

        String messageId = request.headers()
                .firstHeader(Constants.MESSAGE_ID);

        return validator
                .validateOptionalQueryParams(request, EVENT_FILTER_PARAMS)
                .flatMap(req -> {

                    EventQueryParams filter = new EventQueryParams(
                            req.queryParam(Constants.STATUS_PARAM).orElse(null),
                            req.queryParam(Constants.EVENTTYPE_PARAM).orElse(null)
                    );

                    return auditUseCase
                            .findEvents(rqMapper.toModel(filter))
                            .map(rqMapper::toDTO)
                            .collectList();
                })
                .flatMap(dto ->
                        ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(
                                        StructResponse.structureRS(
                                                dto,
                                                HttpStatus.OK.value(),
                                                messageId
                                        )
                                )
                );
    }

    public Mono<ServerResponse> getCreditByClientId(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        return validator.requirePathVariables(request, Set.of(CLIENTID_PARAM))
                .flatMap( req -> {
                    String clientId = request.pathVariable(CLIENTID_PARAM);

                    return auditUseCase.getCreditByIdClient(clientId)
                            .map(rqMapper::toDTO)
                            .flatMap(dto ->
                                    ServerResponse.ok()
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .bodyValue(
                                                    StructResponse.structureRS(
                                                            dto,
                                                            HttpStatus.OK.value(),
                                                            messageId
                                                    )
                                            )
                            );
                });

    }

    public Mono<ServerResponse> getAllCredits(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        return auditUseCase.getAllCredits()
                .map(rqMapper::toDTO)
                .collectList()
                .flatMap(dto ->
                        ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(
                                        StructResponse.structureRS(
                                                dto,
                                                HttpStatus.OK.value(),
                                                messageId
                                        )
                                )
                );
    }

    public Mono<ServerResponse> getCreditsByState(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        return validator.requireQueryParams(request, STATE_PARAMS)
                .flatMap(req -> {

                    Boolean state = Boolean.valueOf(
                            req.queryParam(Constants.STATE_PARAM).orElseThrow()
                    );

                    return auditUseCase.getAllCreditsByState(state)
                            .map(rqMapper::toDTO)
                            .collectList();
                })
                .flatMap(dto ->
                        ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(
                                        StructResponse.structureRS(
                                                dto,
                                                HttpStatus.OK.value(),
                                                messageId
                                        )
                                )
                );
    }

    public Mono<ServerResponse> getCreditsGreaterThan(ServerRequest request) {

        String messageId = request.headers()
                .firstHeader(Constants.MESSAGE_ID);

        return validator.requireQueryParams(request, LIMIT_PARAMS)
                .flatMap(req -> {
                    BigDecimal amount = new BigDecimal(
                            req.queryParam(Constants.AMOUNT_PARAM)
                                    .orElseThrow()
                    );

                    return auditUseCase
                            .getAllCreditsGreaterThan(amount)
                            .map(rqMapper::toDTO)
                            .collectList();
                })
                .flatMap(dto ->
                        ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(
                                        StructResponse.structureRS(
                                                dto,
                                                HttpStatus.OK.value(),
                                                messageId
                                        )
                                )
                );
    }
}
