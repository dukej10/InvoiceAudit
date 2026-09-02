package co.com.credit.usecase.audit;

import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.EventFilter;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.CreditRepository;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class AuditUseCase {

    private final ProcessedEventRepository processedEventRepository;
    private final CreditRepository creditRepository;
    public Flux<ProcessedEvent> getAllByIdClient(String clientId) {
        return processedEventRepository.getAllByClientId(clientId);
    }

    public Mono<Credit> getCreditByIdClient(String clientId) {
        return creditRepository.getByClientId(clientId);
    }

    public Flux<Credit> getAllCreditsByState(Boolean state) {
        return creditRepository.findByStatus(state);
    }

    public Flux<ProcessedEvent> findEvents(EventFilter filter) {
        if (filter.status() != null) {
            return processedEventRepository.findByStatus(filter.status());
        }

        if (filter.eventType() != null) {
            return processedEventRepository.findByEventType(filter.eventType());
        }

        return processedEventRepository.getAll();


    }

    public Flux<Credit> getAllCredits() {
        return creditRepository.getAll();
    }

    public Flux<Credit> getAllCreditsGreaterThan(BigDecimal currentCreditLimit) {
        return creditRepository.findCreditsWithCurrentCreditLimitGreaterThan(currentCreditLimit);
    }

}
