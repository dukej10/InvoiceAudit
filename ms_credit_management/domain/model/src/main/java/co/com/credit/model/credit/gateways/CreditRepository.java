package co.com.credit.model.credit.gateways;

import co.com.credit.model.credit.Credit;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface CreditRepository {

    Mono<Credit> saveCredit(Credit credit);

    Mono<Credit> findByClientId(String clientId);

    Mono<Credit> findByClientIdAndCreditStateTrue(String clientId);

    Mono<Credit> getByClientId(String clientId);

    Flux<Credit> getAll();

    Flux<Credit> findByStatus(Boolean status);

    Flux<Credit> findCreditsWithCurrentCreditLimitGreaterThan(BigDecimal currentCreditLimit);


}
