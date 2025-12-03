package com.saas.notification.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;

@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    private final SmsProvider smsProvider;

    public SmsService(SmsProvider smsProvider) {
        this.smsProvider = smsProvider;
    }

    public CompletableFuture<Boolean> sendAsync(String to, String message) {
        if (!smsProvider.isEnabled()) {
            log.debug("SMS is disabled, skipping send to {}", to);
            return CompletableFuture.completedFuture(false);
        }
        return smsProvider.sendAsync(to, message);
    }

    public CompletableFuture<Boolean> sendVerificationCode(String to, String code) {
        String message = String.format("Your verification code is: %s", code);
        return sendAsync(to, message);
    }

    public CompletableFuture<Boolean> sendPasswordResetCode(String to, String code) {
        String message = String.format("Your password reset code is: %s", code);
        return sendAsync(to, message);
    }

    public boolean isEnabled() {
        return smsProvider.isEnabled();
    }
}

