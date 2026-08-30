package co.com.credit.events.entities;

import co.com.credit.events.handlers.EventType;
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
        EventType eventType,

        @NotBlank
        @JsonProperty("clientId")
        String clientId,

        @NotNull
        @Positive
        @JsonProperty("totalAmount")
        BigDecimal totalAmount

) {
}