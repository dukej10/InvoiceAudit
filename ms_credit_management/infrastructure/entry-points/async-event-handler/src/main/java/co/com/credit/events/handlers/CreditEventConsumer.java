package co.com.credit.events.handlers;

import co.com.credit.events.entities.CreditEvent;
import co.com.credit.model.credit.Credit;
import co.com.credit.usecase.credit.CreditUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Delivery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.Receiver;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditEventConsumer {

    private final Receiver receiver;
    private final ObjectMapper objectMapper;
    private final CreditUseCase creditUseCase;

    @Value("${rabbitmq.queue:audit-queue}")
    private String queue;

    @EventListener(ApplicationReadyEvent.class)
    public void startConsuming() {
        receiver.consumeAutoAck(queue)
                .map(this::toJson)
                .flatMap(this::handle)
                .subscribe(
                        unused -> {},
                        error -> log.error("[RABBITMQ] Error inesperado en el consumidor", error)
                );
        log.info("Consumidor de eventos de crédito iniciado → cola: {}", queue);
    }

    private String toJson(Delivery delivery) {
        return new String(delivery.getBody(), StandardCharsets.UTF_8);
    }

    private Mono<Void> handle(String json) {
        return deserialize(json)
                .doOnNext(e -> log.info(
                        "[RABBITMQ] Evento recibido → type: {}, messageId: {}, clientId: {}",
                        e.eventType(), e.messageId(), e.clientId()))
                .flatMap(this::dispatch)
                .onErrorResume(error -> Mono.empty());
    }

    private Mono<CreditEvent> deserialize(String json) {
        return Mono.fromCallable(() -> objectMapper.readValue(json, CreditEvent.class))
                .doOnError(e -> log.error("[RABBITMQ] JSON inválido. Mensaje descartado: {}", json, e))
                .onErrorResume(e -> Mono.empty());
    }

    private Mono<Void> dispatch(CreditEvent event) {
        return switch (event.eventType()) {
            case BUY -> creditUseCase
                    .saveCredit(event.messageId(), event.clientId(), event.totalAmount())
                    .doOnSuccess(c -> logResult(event, c))
                    .doOnError(e -> logError(event, e))
                    .then();
            case CLOSE_CREDIT -> creditUseCase
                    .closeCredit(event.clientId(), event.messageId())
                    .doOnSuccess(c -> logResult(event, c))
                    .doOnError(e -> logError(event, e))
                    .then();
        };
    }

    private void logResult(CreditEvent event, Credit credit) {
        if (credit == null) {
            log.info("[CREDIT DUPLICATE] Evento ya procesado → messageId: {}", event.messageId());
            return;
        }
        log.info("[CREDIT SUCCESS] messageId: {}, clientId: {}, eventType: {}",
                event.messageId(), event.clientId(), event.eventType());
    }

    private void logError(CreditEvent event, Throwable error) {
        log.error("[CREDIT ERROR] messageId: {}, clientId: {}, eventType: {}, error: {}",
                event.messageId(), event.clientId(), event.eventType(), error.getMessage(), error);
    }
}