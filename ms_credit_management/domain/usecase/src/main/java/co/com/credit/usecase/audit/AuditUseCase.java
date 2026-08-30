package co.com.credit.usecase.audit;

import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.CreditRepository;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class AuditUseCase {

    private final ProcessedEventRepository processedEventRepository;
    private final CreditRepository creditRepository;
    public Flux<ProcessedEvent> getAllByIdClient(String clientId) {
        return processedEventRepository.getAllByClientId(clientId);
    }

    public Flux<ProcessedEvent> getAll() {
        return processedEventRepository.getAll();
    }

    public Mono<Credit> getCreditByIdClient(String clientId) {
        return creditRepository.getByClientId(clientId);
    }

    public Flux<Credit> getAllCredits() {
        return creditRepository.getAll();
    }
}
