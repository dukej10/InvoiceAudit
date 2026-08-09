package co.com.credit.usecase.credit;

import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.gateways.CreditRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class CreditUseCase {

    private final CreditRepository creditRepository;

    public Mono<Credit> saveCredit(String clientId, BigDecimal amount) {
        return creditRepository.findByClientId(clientId)
                .map(credit -> {
                    credit.setCurrentCreditLimit(credit.getCurrentCreditLimit().add(amount));
                    credit.setUpdatedDate(Utility.nowColombia());
                    return credit;
                })
                .switchIfEmpty( Mono.defer(()->
                        creditRepository.saveCredit(
                        Credit.builder()
                                .clientId(clientId)
                                .initialCreditLimit(amount)
                                .currentCreditLimit(amount)
                                .creditState(true)
                                .createdDate(Utility.nowColombia())
                                .build()
                        )
                            )
                )
                .flatMap(creditRepository::saveCredit);
    }

    public Mono<Credit> closeCredit (String clientId){
        return creditRepository.findByClientIdAndCreditStateTrue(clientId)
                .map(existing -> {
                    existing.setCreditState(false);
                    existing.setUpdatedDate(Utility.nowColombia());
                    return existing;
                }).flatMap(creditRepository::saveCredit);
    }
}
