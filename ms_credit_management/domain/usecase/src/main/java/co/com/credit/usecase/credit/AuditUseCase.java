package co.com.credit.usecase.credit;

import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
public class AuditUseCase {

    private final ProcessedEventRepository processedEventRepository;

    public Flux<ProcessedEvent> getAllByIdClient(String clientId) {
        return processedEventRepository.getAllByClientId(clientId);
    }

    public Flux<ProcessedEvent> getAll() {
        return processedEventRepository.getAll();
    }
}
