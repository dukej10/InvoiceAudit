package co.com.credit.usecase.credit;

import co.com.credit.model.credit.Credit;
import co.com.credit.usecase.Utility;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
@UtilityClass
public class CreditService {

    public Credit create(String clientId, BigDecimal amount) {
        return Credit.builder()
                .clientId(clientId)
                .initialCreditLimit(amount)
                .currentCreditLimit(amount)
                .creditState(true)
                .createdDate(Utility.nowColombia())
                .updatedDate(Utility.nowColombia())
                .build();
    }

    public Credit increaseLimit(Credit credit, BigDecimal amount) {
        credit.setCurrentCreditLimit(credit.getCurrentCreditLimit().add(amount));
        credit.setUpdatedDate(Utility.nowColombia());
        return credit;
    }

    public Credit close(Credit credit) {
        credit.setCreditState(false);
        credit.setUpdatedDate(Utility.nowColombia());
        return credit;
    }
}
