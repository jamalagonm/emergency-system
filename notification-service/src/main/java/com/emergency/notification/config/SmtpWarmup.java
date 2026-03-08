package com.emergency.notification.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpWarmup {

    private final JavaMailSender mailSender;

    @Value("${app.mail.to}")
    private String recipientEmail;

    @Value("${app.mail.from}")
    private String fromEmail;

    /**
     * Calienta la conexión SMTP al iniciar el servicio.
     * Envía un correo de prueba para pre-establecer la conexión TLS.
     * Esto garantiza que el primer correo real se envíe rápido (<15s).
     */
    @EventListener(ApplicationReadyEvent.class)
    public void warmUpSmtpConnection() {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(recipientEmail);
            msg.setSubject("✅ Sistema de Emergencias - Servicio Activo");
            msg.setText("El servicio de notificaciones de emergencia se ha iniciado correctamente.\n"
                    + "La conexión SMTP está activa y lista para enviar alertas.");

            mailSender.send(msg);
            log.info("🔥 SMTP warmup exitoso - conexión pre-establecida");

        } catch (Exception e) {
            log.warn("⚠️ SMTP warmup falló: {}. El primer correo real será más lento.",
                    e.getMessage());
        }
    }
}
