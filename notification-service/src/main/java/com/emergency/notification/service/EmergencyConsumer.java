package com.emergency.notification.service;

import com.emergency.notification.dto.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmergencyConsumer {

    private final EmailService emailService;

    /**
     * Escucha la cola de emergencias y envía correo de alerta.
     * Si falla, RabbitMQ reintenta según la configuración (3 intentos).
     * Si agota los reintentos, el mensaje va a la Dead Letter Queue.
     */
    private static final String EMERGENCY_TYPE = "Emergency";

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void handleEvent(Message message) {
        log.info("Evento recibido de la cola: vehiclePlate={}, type={}, status={}, timestamp={}",
                message.getVehiclePlate(), message.getType(), message.getStatus(), message.getTimestamp());

        if (!EMERGENCY_TYPE.equalsIgnoreCase(message.getType())) {
            log.info("Evento tipo '{}' para placa '{}' no es emergencia, ignorado",
                    message.getType(), message.getVehiclePlate());
            return;
        }

        log.warn("EMERGENCIA detectada: vehiclePlate={}, type={}, status={}, timestamp={}",
                message.getVehiclePlate(), message.getType(), message.getStatus(), message.getTimestamp());

        try {
            emailService.sendEmergencyAlert(message);
            log.info("Alerta procesada exitosamente para placa '{}'", message.getVehiclePlate());

        } catch (Exception e) {
            log.error("Error enviando correo para placa '{}': {}",
                    message.getVehiclePlate(), e.getMessage());
            // Lanzar excepción para que RabbitMQ reintente
            throw new RuntimeException("Fallo al enviar correo de emergencia", e);
        }
    }

}
