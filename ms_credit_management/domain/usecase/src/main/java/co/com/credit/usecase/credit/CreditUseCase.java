package co.com.credit.usecase.credit;

import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.CreditEventType;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.CreditRepository;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class CreditUseCase {

    private final CreditRepository creditRepository;
    private final ProcessedEventRepository processedEventRepository;

    public Mono<Credit> saveCredit(
            String messageId,
            String clientId,
            BigDecimal amount) {

        return processedEventRepository.existsByMessageId(messageId)
                .flatMap(processed -> processed
                                ? Mono.empty()
                                : processNewEvent(
                                messageId,
                                clientId,
                                amount
                        )
                );
    }

    private Mono<Credit> processNewEvent(
            String messageId,
            String clientId,
            BigDecimal amount) {

        return creditRepository.findByClientId(clientId)
                .flatMap(credit ->
                        processExistingCredit(
                                credit,
                                messageId,
                                clientId,
                                amount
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

    private Mono<Credit> processExistingCredit(
            Credit credit,
            String messageId,
            String clientId,
            BigDecimal amount) {

        Credit updatedCredit = updateExistingCredit(
                credit,
                amount
        );

        return saveCreditWithEvent(
                updatedCredit,
                messageId,
                clientId,
                amount,
                CreditEventType.CREDIT_UPDATED
        );
    }

    private Mono<Credit> createCredit(
            String messageId,
            String clientId,
            BigDecimal amount) {

        Credit credit = Credit.builder()
                .clientId(clientId)
                .initialCreditLimit(amount)
                .currentCreditLimit(amount)
                .creditState(true)
                .createdDate(Utility.nowColombia())
                .updatedDate(Utility.nowColombia())
                .build();

        return saveCreditWithEvent(
                credit,
                messageId,
                clientId,
                amount,
                CreditEventType.CREDIT_CREATED
        );
    }

    private Credit updateExistingCredit(
            Credit credit,
            BigDecimal amount) {

        credit.setCurrentCreditLimit(
                credit.getCurrentCreditLimit().add(amount)
        );
        credit.setUpdatedDate(Utility.nowColombia());

        return credit;
    }

    private Mono<Credit> saveCreditWithEvent(
            Credit credit,
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType) {

        return creditRepository.saveCredit(credit)
                .flatMap(savedCredit ->
                        saveProcessedEvent(
                                messageId,
                                clientId,
                                amount,
                                eventType
                        ).thenReturn(savedCredit)
                );
    }

    private Mono<ProcessedEvent> saveProcessedEvent(
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType) {

        ProcessedEvent event = ProcessedEvent.builder()
                .messageId(messageId)
                .clientId(clientId)
                .amount(amount)
                .eventType(eventType.name())
                .status("PROCESSED")
                .processedDate(Utility.nowColombia())
                .build();

        return processedEventRepository.save(event);
    }

    public Mono<Credit> closeCredit(String clientId) {
        return creditRepository.findByClientIdAndCreditStateTrue(clientId)
                .map(this::closeExistingCredit)
                .flatMap(creditRepository::saveCredit);
    }

    private Credit closeExistingCredit(Credit credit) {
        credit.setCreditState(false);
        credit.setUpdatedDate(Utility.nowColombia());

        return credit;
    }
}

