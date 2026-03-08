package com.emergency.notification.service;

import com.emergency.notification.dto.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.to}")
    private String recipientEmail;

    @Value("${app.mail.from}")
    private String fromEmail;

    public void sendEmergencyAlert(Message message) throws MessagingException {
        long startTime = System.currentTimeMillis();

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(recipientEmail);
        helper.setSubject("Alerta de Emergencia");
        helper.setText(buildEmailBody(message), false);

        mailSender.send(mimeMessage);

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("Correo enviado exitosamente para placa '{}' en {}ms",
                message.getVehiclePlate(), elapsed);
    }

    private String buildEmailBody(Message message) {
        return String.format(
                "Alerta de Emergencia\n\nPlaca: %s\nEstado: %s\nEvento: %s\nFecha/Hora: %s",
                message.getVehiclePlate() != null ? message.getVehiclePlate() : "",
                message.getStatus() != null ? message.getStatus() : "",
                message.getType() != null ? message.getType() : "",
                message.getTimestamp() != null ? message.getTimestamp() : ""
        );
    }
}