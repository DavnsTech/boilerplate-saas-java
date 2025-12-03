package com.saas.notification.sms;

import java.util.concurrent.CompletableFuture;

public interface SmsProvider {

    CompletableFuture<Boolean> sendAsync(String to, String message);

    String getProviderName();

    boolean isConfigured();

    boolean isEnabled();
}

