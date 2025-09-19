package com.sura.comunicaciones.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine templateEngine;

    public void sendWelcomeEmail(String email, UUID clienteId) {
        try {
            log.info("Enviando correo de bienvenida a: {}", email);

            Context context = new Context();
            context.setVariable("clienteId", clienteId.toString());
            context.setVariable("email", email);
            context.setVariable("fecha", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            context.setVariable("nombreCliente", extractNameFromEmail(email));

            String htmlContent = templateEngine.process("email-bienvenida", context);

            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("🎉 ¡Felicidades! Tu afiliación a SURA ha sido aprobada");
            helper.setText(htmlContent, true);
            helper.setFrom("no-reply@sura.com");

            javaMailSender.send(mimeMessage);
            log.info("Correo de bienvenida enviado exitosamente a {}", email);

        } catch (MessagingException | MailException e) {
            log.error("ERROR al enviar correo de bienvenida a {}: {}", email, e.getMessage());
            throw new RuntimeException("Error enviando correo de bienvenida", e);
        }
    }

    public void sendValidationFailedEmail(String email, UUID clienteId) {
        try {
            log.warn("Enviando correo de validación fallida a: {}", email);

            Context context = new Context();
            context.setVariable("clienteId", clienteId.toString());
            context.setVariable("email", email);
            context.setVariable("fecha", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            context.setVariable("nombreCliente", extractNameFromEmail(email));

            String htmlContent = templateEngine.process("email-validacion-fallida", context);

            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("📋 Novedad en tu proceso de afiliación SURA");
            helper.setText(htmlContent, true);
            helper.setFrom("no-reply@sura.com");

            javaMailSender.send(mimeMessage);
            log.warn("Correo de validación fallida enviado exitosamente a {}", email);

        } catch (MessagingException | MailException e) {
            log.error("ERROR al enviar correo de validación fallida a {}: {}", email, e.getMessage());
            throw new RuntimeException("Error enviando correo de validación fallida", e);
        }
    }

    private String extractNameFromEmail(String email) {
        // Extrae el nombre del email (antes del @) y lo capitaliza
        String[] parts = email.split("@");
        if (parts.length > 0) {
            String name = parts[0].replace(".", " ").replace("_", " ");
            return capitalize(name);
        }
        return "Estimado/a Cliente";
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        String[] words = str.split(" ");
        StringBuilder capitalized = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                          .append(word.substring(1).toLowerCase())
                          .append(" ");
            }
        }
        return capitalized.toString().trim();
    }
}
