package com.saas.notification.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.util.concurrent.CompletableFuture;

@Component
public class SmtpEmailProvider implements EmailProvider {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailProvider.class);

    private final JavaMailSender mailSender;

    public SmtpEmailProvider(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    @Async
    public CompletableFuture<Boolean> sendAsync(EmailMessage message) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                MimeMessage mimeMessage = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                helper.setTo(message.to());
                helper.setSubject(message.subject());
                helper.setText(message.body(), message.html());

                if (message.from() != null) {
                    helper.setFrom(message.from());
                }
                if (message.replyTo() != null) {
                    helper.setReplyTo(message.replyTo());
                }
                if (message.cc() != null && !message.cc().isEmpty()) {
                    helper.setCc(message.cc().toArray(new String[0]));
                }
                if (message.bcc() != null && !message.bcc().isEmpty()) {
                    helper.setBcc(message.bcc().toArray(new String[0]));
                }
                if (message.attachments() != null) {
                    for (EmailMessage.Attachment att : message.attachments()) {
                        helper.addAttachment(att.filename(),
                            () -> new java.io.ByteArrayInputStream(att.content()),
                            att.contentType());
                    }
                }

                mailSender.send(mimeMessage);
                log.info("Email sent to {}", message.to());
                return true;
            } catch (MessagingException e) {
                log.error("Failed to send email to {}: {}", message.to(), e.getMessage());
                return false;
            }
        });
    }

    @Override
    public String getProviderName() {
        return "SMTP";
    }

    @Override
    public boolean isConfigured() {
        return mailSender != null;
    }
}

