package co.com.credit.usecase.credit;

import co.com.credit.model.credit.CreditEventType;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.ProcessedEventStatus;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import co.com.credit.usecase.Utility;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class ProcessedEventService {

    private final ProcessedEventRepository processedEventRepository;

    public Mono<Boolean> isProcessed(String messageId) {
        return processedEventRepository.existsByMessageIdAndStatus(
                messageId,
                ProcessedEventStatus.PROCESSED.name()
        );
    }

    public Mono<ProcessedEvent> markAsProcessed(
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType) {

        return saveEvent(
                messageId,
                clientId,
                amount,
                eventType,
                ProcessedEventStatus.PROCESSED,
                null
        );
    }

    public Mono<ProcessedEvent> markAsFailed(
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType,
            Throwable error) {

        return saveEvent(
                messageId,
                clientId,
                amount,
                eventType,
                ProcessedEventStatus.FAILED,
                error.getMessage()
        );
    }

    private Mono<ProcessedEvent> saveEvent(
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType,
            ProcessedEventStatus status,
            String errorMessage) {

        ProcessedEvent event = ProcessedEvent.builder()
                .messageId(messageId)
                .clientId(clientId)
                .totalAmount(amount)
                .eventType(eventType.name())
                .status(status.name())
                .processedDate(Utility.nowColombia())
                .errorMessage(errorMessage)
                .build();

        return processedEventRepository.save(event);
    }
}