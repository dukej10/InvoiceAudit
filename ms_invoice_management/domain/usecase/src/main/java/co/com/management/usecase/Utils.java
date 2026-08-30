package co.com.management.usecase;

import co.com.management.model.events.BuyMessage;
import co.com.management.model.events.EventType;
import co.com.management.model.invoice.Invoice;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.UUID;

@UtilityClass
public class Utils {

    public BuyMessage structMsg(UUID clientId, BigDecimal totalAmount, EventType eventType) {
        return BuyMessage.builder()
                .messageId(UUID.randomUUID())
                .clientId(clientId)
                .totalAmount(totalAmount)
                .eventType(eventType)
                .build();
    }



}
