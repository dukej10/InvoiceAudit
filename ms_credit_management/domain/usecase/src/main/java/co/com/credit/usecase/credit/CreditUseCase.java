package co.com.credit.usecase.credit;

import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.CreditEventType;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.CreditRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class CreditUseCase {

    private final CreditRepository creditRepository;
    private final ProcessedEventService processedEventService;


    public Mono<Void> process(ProcessedEvent event) {
        return switch (event.getEventType()) {
            case "BUY" -> saveCredit(
                    event.getMessageId(),
                    event.getClientId(),
                    event.getTotalAmount()
            ).then();

            case "CLOSE_CREDIT" -> closeCredit(
                    event.getClientId(),
                    event.getMessageId()
            ).then();

            default -> Mono.error(
                    new IllegalArgumentException(
                            "Tipo de evento no soportado: " + event.getEventType()
                    )
            );
        };
    }

    public Mono<Credit> saveCredit(
            String messageId,
            String clientId,
            BigDecimal amount) {

        return processedEventService.isProcessed(messageId)
                .flatMap(processed -> processed
                        ? Mono.empty()
                        : processNewCredit(messageId, clientId, amount)
                );
    }

    private Mono<Credit> processNewCredit(
            String messageId,
            String clientId,
            BigDecimal amount) {

        return creditRepository.findByClientId(clientId)
                .map(credit ->
                        CreditService.increaseLimit(credit, amount)
                )
                .flatMap(credit ->
                        saveWithEvent(
                                credit,
                                messageId,
                                clientId,
                                amount,
                                CreditEventType.CREDIT_UPDATED
                        )
                )
                .switchIfEmpty(
                        Mono.defer(() ->
                                createCredit(
                                        messageId,
                                        clientId,
                                        amount
                                )
                        )
                );
    }

    private Mono<Credit> createCredit(
            String messageId,
            String clientId,
            BigDecimal amount) {

        Credit credit = CreditService.create(
                clientId,
                amount
        );

        return saveWithEvent(
                credit,
                messageId,
                clientId,
                amount,
                CreditEventType.CREDIT_CREATED
        );
    }

    public Mono<Credit> closeCredit(
            String clientId,
            String messageId) {

        return processedEventService.isProcessed(messageId)
                .flatMap(processed -> processed
                        ? Mono.empty()
                        : creditRepository
                        .findByClientIdAndCreditStateTrue(clientId)
                        .map(CreditService::close)
                        .flatMap(credit ->
                                saveWithEvent(
                                        credit,
                                        messageId,
                                        clientId,
                                        null,
                                        CreditEventType.CREDIT_CLOSED
                                )
                        )
                );
    }

    private Mono<Credit> saveWithEvent(
            Credit credit,
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType) {

        return creditRepository.saveCredit(credit)
                .flatMap(saved ->
                        processedEventService
                                .markAsProcessed(
                                        messageId,
                                        clientId,
                                        amount,
                                        eventType
                                )
                                .thenReturn(saved)
                );
    }
}