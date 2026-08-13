package co.com.credit.events.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreditEvent(

        @NotBlank
        @JsonProperty("messageId")
        String messageId,

        @NotBlank
        @JsonProperty("eventType")
        String eventType,

        @NotBlank
        @JsonProperty("clientId")
        String clientId,

        @NotNull
        @Positive
        @JsonProperty("totalAmount")
        BigDecimal totalAmount

) {
}