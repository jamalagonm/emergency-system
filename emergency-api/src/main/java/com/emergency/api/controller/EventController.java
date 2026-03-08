package com.emergency.api.controller;

import com.emergency.api.dto.ApiResponse;
import com.emergency.api.dto.EventRequest;
import com.emergency.api.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @Value("${app.instance-name}")
    private String instanceName;

    /**
     * POST /api/events
     * Recibe un payload de evento.
     */
    @PostMapping
    public Mono<ResponseEntity<?>> receiveEvent(@Valid @RequestBody EventRequest request) {
        log.info("[{}] Payload recibido: plate={}, type={}",
                instanceName, request.getVehiclePlate(), request.getType());

        return eventService.processEvent(request)
                .thenReturn(ResponseEntity
                        .status(HttpStatus.ACCEPTED)
                        .<ApiResponse>body(ApiResponse.success(
                                request.getVehiclePlate(),
                                instanceName,
                                "Evento recibido y encolado para procesamiento"
                        )));
    }

    /**
     * GET /api/events/ping
     * Endpoint de prueba para verificar qué instancia responde.
     */
    @GetMapping("/ping")
    public Mono<ResponseEntity<ApiResponse>> ping() {
        return Mono.just(ResponseEntity.ok(
                ApiResponse.success(null, instanceName, "pong desde " + instanceName)
        ));
    }
}
