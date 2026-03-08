package com.emergency.api.service;

import com.emergency.api.dto.Message;
import com.emergency.api.dto.EventRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.instance-name}")
    private String instanceName;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Mono<Void> processEvent(EventRequest request) {
        return Mono.fromRunnable(() -> {
            String timestamp = ZonedDateTime.now(ZoneId.of("America/Bogota"))
                    .format(TIMESTAMP_FORMATTER);

            log.info("[{}] Evento recibido - placa='{}' tipo='{}' estado='{}' timestamp='{}'",
                    instanceName, request.getVehiclePlate(), request.getType(),
                    request.getStatus(), timestamp);

            Message message = Message.builder()
                    .type(request.getType())
                    .vehiclePlate(request.getVehiclePlate())
                    .coordinates(request.getCoordinates())
                    .status(request.getStatus())
                    .timestamp(timestamp)
                    .build();

            rabbitTemplate.convertAndSend(exchange, routingKey, message);

            log.info("[{}] Evento placa='{}' tipo='{}' timestamp='{}' → encolado en RabbitMQ",
                    instanceName, request.getVehiclePlate(), request.getType(), timestamp);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
