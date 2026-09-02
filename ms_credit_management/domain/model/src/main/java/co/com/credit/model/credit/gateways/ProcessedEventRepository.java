package co.com.credit.model.credit.gateways;

import co.com.credit.model.credit.ProcessedEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProcessedEventRepository {
    Mono<Boolean> existsByMessageIdAndStatus(
            String messageId,
            String status
    );
    Mono<ProcessedEvent> save(ProcessedEvent event);

    Flux<ProcessedEvent> getAllByClientId(String clientId);

    Flux<ProcessedEvent> getAll();

    Flux<ProcessedEvent> findByEventType(String eventType);

    Flux<ProcessedEvent> findByStatus(String status);

}
