package co.com.credit.events.handlers;

import co.com.credit.events.dto.CreditEventDTO;
import co.com.credit.events.mapper.EventMapper;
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
                .map(this::toJson)
                .flatMap(this::handle)
                .subscribe(
                        unused -> {},
                        error -> log.error(
                                "[RABBITMQ] Error inesperado en el consumidor",
                                error
                        )
                );

        log.info(
                "[RABBITMQ] Consumidor de eventos de crédito iniciado → cola: {}",
                queue
        );
    }

    private String toJson(Delivery delivery) {
        return new String(
                delivery.getBody(),
                StandardCharsets.UTF_8
        );
    }

    private Mono<Void> handle(String json) {
        return deserialize(json)
                .map(eventMapper::toModel)
                .doOnNext(event -> log.info(
                        "[RABBITMQ] Evento recibido → type: {}, messageId: {}, clientId: {}",
                        event.getEventType(),
                        event.getMessageId(),
                        event.getClientId()
                ))
                .flatMap(creditUseCase::process)
                .doOnError(error ->
                        log.error(
                                "[RABBITMQ] Error procesando evento",
                                error
                        )
                )
                .onErrorResume(error -> Mono.empty());
    }

    private Mono<CreditEventDTO> deserialize(String json) {
        return Mono.fromCallable(() ->
                objectMapper.readValue(json, CreditEventDTO.class)
        ).doOnError(error ->
                log.error(
                        "[RABBITMQ] JSON inválido. Mensaje descartado",
                        error
                )
        );
    }

}