package co.com.credit.usecase.credit;

import co.com.credit.model.credit.CreditEventType;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import co.com.credit.usecase.Utility;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;


@RequiredArgsConstructor
public class ProcessedEventService {
    private static final String PROCESSED_STATUS = "PROCESSED";
    private final ProcessedEventRepository processedEventRepository;

    public Mono<Boolean> isProcessed(String messageId) {
        return processedEventRepository.existsByMessageId(messageId);
    }

    public Mono<ProcessedEvent> markAsProcessed(
            String messageId,
            String clientId,
            BigDecimal amount,
            CreditEventType eventType) {

        ProcessedEvent event = ProcessedEvent.builder()
                .messageId(messageId)
                .clientId(clientId)
                .amount(amount)
                .eventType(eventType.name())
                .status(PROCESSED_STATUS)
                .processedDate(Utility.nowColombia())
                .build();

        return processedEventRepository.save(event);
    }
}
