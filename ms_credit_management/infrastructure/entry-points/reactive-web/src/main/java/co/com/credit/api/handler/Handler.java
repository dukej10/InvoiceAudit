package co.com.credit.api.handler;

import co.com.credit.api.Constants;
import co.com.credit.api.dto.CreditDTO;
import co.com.credit.api.dto.StructResponse;
import co.com.credit.api.dto.mapper.RQMapper;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.usecase.credit.AuditUseCase;
import co.com.credit.usecase.credit.CreditUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class Handler {

    private final CreditUseCase creditUseCase;
    private final AuditUseCase auditUseCase;
    private final RequestValidator validator;
    private final RQMapper rqMapper;


    public Mono<ServerResponse> getAuditByClientId(ServerRequest request) {
        String messageId = request.headers().firstHeader(Constants.MESSAGE_ID);

        String clientId = request.pathVariable("clientId");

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
    }

    public Mono<ServerResponse> getAllAudit(ServerRequest request) {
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

}
