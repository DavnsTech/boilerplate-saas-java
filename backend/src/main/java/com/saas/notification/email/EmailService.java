package com.saas.notification.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final EmailProvider emailProvider;
    private final TemplateEngine templateEngine;

    public EmailService(EmailProvider emailProvider, TemplateEngine templateEngine) {
        this.emailProvider = emailProvider;
        this.templateEngine = templateEngine;
    }

    public CompletableFuture<Boolean> sendAsync(String to, String subject, String body) {
        EmailMessage message = EmailMessage.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .html(true)
                .build();
        return emailProvider.sendAsync(message);
    }

    public CompletableFuture<Boolean> sendTemplateAsync(String to, String subject,
                                                         String templateName, Map<String, Object> variables) {
        Context context = new Context();
        context.setVariables(variables);
        String body = templateEngine.process(templateName, context);

        return sendAsync(to, subject, body);
    }

    public CompletableFuture<Boolean> sendPasswordReset(String to, String resetLink) {
        return sendTemplateAsync(to, "Password Reset", "email/password-reset",
                Map.of("resetLink", resetLink));
    }

    public CompletableFuture<Boolean> sendWelcome(String to, String userName) {
        return sendTemplateAsync(to, "Welcome!", "email/welcome",
                Map.of("userName", userName));
    }

    public CompletableFuture<Boolean> sendEmailVerification(String to, String verificationLink) {
        return sendTemplateAsync(to, "Verify your email", "email/verify-email",
                Map.of("verificationLink", verificationLink));
    }
}

