package co.com.management.usecase;

import co.com.management.model.events.BuyMessage;
import co.com.management.model.events.EventType;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.UUID;

@UtilityClass
public class Utils {

    public BuyMessage structMsg(UUID clientId, BigDecimal totalAmount, EventType eventType, UUID messageId) {
        return BuyMessage.builder()
                .messageId(messageId)
                .clientId(clientId)
                .totalAmount(totalAmount)
                .eventType(eventType)
                .build();
    }



}
