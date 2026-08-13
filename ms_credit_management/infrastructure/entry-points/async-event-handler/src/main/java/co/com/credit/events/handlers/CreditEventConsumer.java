package co.com.credit.events.handlers;

import co.com.credit.events.entities.CreditEvent;
import co.com.credit.events.mapper.EventMapper;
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
    private final EventMapper eventMapper;

    @Value("${rabbitmq.queue:audit-queue}")
    private String queue;

    @EventListener(ApplicationReadyEvent.class)
    public void startConsuming() {
        receiver.consumeAutoAck(queue)
                .map(this::extractMessage)
                .flatMap(this::processMessage)
                .subscribe(
                        ignored -> {
                        },
                        this::handleConsumerError
                );

        logConsumerStarted();
    }

    private String extractMessage(Delivery delivery) {
        return new String(
                delivery.getBody(),
                StandardCharsets.UTF_8
        );
    }

    private Mono<Void> processMessage(String json) {
        logReceivedMessage(json);

        return parseEvent(json)
                .flatMap(this::processCreditEvent);
    }

    private Mono<CreditEvent> parseEvent(String json) {
        return Mono.fromCallable(() ->
                        objectMapper.readValue(json, CreditEvent.class)
                )
                .onErrorResume(error -> handleInvalidMessage(json, error));
    }

    private Mono<Void> processCreditEvent(CreditEvent event) {
        return creditUseCase.saveCredit(
                        event.messageId(),
                        event.clientId(),
                        event.totalAmount()
                )
                .doOnSuccess(credit -> logProcessingResult(event, credit))
                .doOnError(error -> logProcessingError(event, error))
                .then();
    }

    private Mono<CreditEvent> handleInvalidMessage(
            String json,
            Throwable error) {

        log.error(
                "[RABBITMQ] JSON inválido. Mensaje descartado: {}",
                json,
                error
        );

        return Mono.empty();
    }

    private void logReceivedMessage(String json) {
        log.info(
                "[RABBITMQ] Evento de crédito recibido: {}",
                json
        );
    }

    private void logProcessingResult(
            CreditEvent event,
            Credit credit) {

        if (credit == null) {
            logDuplicateEvent(event);
            return;
        }

        log.info(
                "[CREDIT SUCCESS] Crédito aplicado → messageId: {}, clientId: {}",
                event.messageId(),
                credit.getClientId()
        );
    }

    private void logDuplicateEvent(CreditEvent event) {
        log.info(
                "[CREDIT DUPLICATE] Evento ya procesado → messageId: {}",
                event.messageId()
        );
    }

    private void logProcessingError(
            CreditEvent event,
            Throwable error) {

        log.error(
                "[CREDIT ERROR] Fallo al aplicar crédito → " +
                        "messageId: {}, clientId: {}, monto: {}, error: {}",
                event.messageId(),
                event.clientId(),
                event.totalAmount(),
                error.getMessage(),
                error
        );
    }

    private void handleConsumerError(Throwable error) {
        log.error(
                "[RABBITMQ] Error inesperado en el consumidor",
                error
        );
    }

    private void logConsumerStarted() {
        log.info(
                "Consumidor de eventos de crédito iniciado → cola: {}",
                queue
        );
    }
}