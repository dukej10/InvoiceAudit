package co.com.management.model.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class BuyMessage {
    private UUID messageId;
    private UUID clientId;
    private BigDecimal totalAmount;
    private EventType eventType;
}
