package com.saas.notification.sms;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.util.concurrent.CompletableFuture;

@Component
public class TwilioSmsProvider implements SmsProvider {

    private static final Logger log = LoggerFactory.getLogger(TwilioSmsProvider.class);

    @Value("${app.sms.twilio.account-sid:}")
    private String accountSid;

    @Value("${app.sms.twilio.auth-token:}")
    private String authToken;

    @Value("${app.sms.twilio.from-number:}")
    private String fromNumber;

    @Value("${app.sms.enabled:false}")
    private boolean enabled;

    private boolean initialized = false;

    @PostConstruct
    public void init() {
        if (isConfigured()) {
            try {
                Twilio.init(accountSid, authToken);
                initialized = true;
                log.info("Twilio SMS provider initialized");
            } catch (Exception e) {
                log.warn("Failed to initialize Twilio: {}", e.getMessage());
            }
        }
    }

    @Override
    @Async
    public CompletableFuture<Boolean> sendAsync(String to, String messageBody) {
        if (!isEnabled() || !initialized) {
            log.warn("SMS not enabled or not configured");
            return CompletableFuture.completedFuture(false);
        }

        return CompletableFuture.supplyAsync(() -> {
            try {
                Message message = Message.creator(
                        new PhoneNumber(to),
                        new PhoneNumber(fromNumber),
                        messageBody
                ).create();

                log.info("SMS sent to {}, SID: {}", to, message.getSid());
                return true;
            } catch (Exception e) {
                log.error("Failed to send SMS to {}: {}", to, e.getMessage());
                return false;
            }
        });
    }

    @Override
    public String getProviderName() {
        return "TWILIO";
    }

    @Override
    public boolean isConfigured() {
        return accountSid != null && !accountSid.isBlank()
                && authToken != null && !authToken.isBlank()
                && fromNumber != null && !fromNumber.isBlank();
    }

    @Override
    public boolean isEnabled() {
        return enabled && initialized;
    }
}

