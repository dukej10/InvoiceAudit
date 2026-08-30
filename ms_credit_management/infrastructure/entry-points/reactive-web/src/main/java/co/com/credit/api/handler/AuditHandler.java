package co.com.credit.api.handler;

import co.com.credit.api.Constants;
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

import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuditHandler {

    private final AuditUseCase auditUseCase;
    private final RequestValidator validator;
    private final RQMapper rqMapper;


    public static final String CLIENTID_PARAM = "clientId";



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
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        return auditUseCase.getAll()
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

}
