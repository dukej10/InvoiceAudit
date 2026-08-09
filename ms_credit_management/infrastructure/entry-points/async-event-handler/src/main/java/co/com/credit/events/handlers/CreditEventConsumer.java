package co.com.credit.events.handlers;

import co.com.credit.usecase.credit.CreditUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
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
                .map(delivery -> new String(
                        delivery.getBody(),
                        StandardCharsets.UTF_8
                ))
                .doOnNext(json ->
                        log.info("[RABBITMQ] Crédito recibido: {}", json)
                )
                .flatMap(this::processMessage)
                .subscribe(
                        null,
                        error -> log.error(
                                "[RABBITMQ] Error en consumidor",
                                error
                        )
                );

        log.info(
                "Consumidor de eventos de crédito iniciado → cola: {}",
                queue
        );
    }

    private Mono<Void> processMessage(String json) {

        return parseEvent(json)
                .flatMap(event ->
                        creditUseCase.saveCredit(
                                        event.clientId(),
                                        event.totalAmount()
                                )
                                .doOnSuccess(credit ->
                                        log.info(
                                                "[CREDIT SUCCESS] Crédito aplicado → clientId: {}",
                                                credit.getClientId()
                                        )
                                )
                                .doOnError(error ->
                                        log.error(
                                                "[CREDIT ERROR] Fallo al aplicar crédito → " +
                                                        "clientId: {}, monto: {}, error: {}",
                                                event.clientId(),
                                                event.totalAmount(),
                                                error.getMessage(),
                                                error
                                        )
                                )
                                .then()
                );
    }

    private Mono<CreditEvent> parseEvent(String json) {

        return Mono.fromCallable(() ->
                        objectMapper.readValue(json, CreditEvent.class)
                )
                .doOnError(error ->
                        log.error(
                                "[RABBITMQ] JSON inválido: {}",
                                json,
                                error
                        )
                )
                .onErrorResume(error -> Mono.empty());
    }
}