package co.com.credit.model.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class ProcessedEvent {
    private String messageId;
    private String clientId;
    private BigDecimal totalAmount;
    private String eventType;
    private String status;
    private LocalDateTime processedDate;
    private String errorMessage;
}
