package co.com.credit.dynamodb.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDbBean
public class ProcessedEventEntity {

    private String messageId;
    private String clientId;
    private BigDecimal amount;
    private String eventType;
    private String status;
    private LocalDateTime processedDate;
    private String errorMessage;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("message_id")
    public String getMessageId() {
        return messageId;
    }

    @DynamoDbSecondaryPartitionKey(
            indexNames = "client_id-index"
    )
    @DynamoDbAttribute("client_id")
    public String getClientId() {
        return clientId;
    }

    @DynamoDbAttribute("amount")
    public BigDecimal getAmount() {
        return amount;
    }

    @DynamoDbAttribute("event_type")
    public String getEventType() {
        return eventType;
    }

    @DynamoDbAttribute("status")
    public String getStatus() {
        return status;
    }

    @DynamoDbAttribute("processed_date")
    public LocalDateTime getProcessedDate() {
        return processedDate;
    }

    @DynamoDbAttribute("error_message")
    public String getErrorMessage() {
        return errorMessage;
    }
}