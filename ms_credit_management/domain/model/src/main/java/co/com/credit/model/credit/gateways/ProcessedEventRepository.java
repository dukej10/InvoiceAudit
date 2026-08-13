package co.com.credit.model.credit.gateways;

import co.com.credit.model.credit.ProcessedEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProcessedEventRepository {
    Mono<Boolean> existsByMessageId(String messageId);

    Mono<ProcessedEvent> save(ProcessedEvent event);

    Flux<ProcessedEvent> getAllByClientId(String clientId);

    Flux<ProcessedEvent> getAll();

}
