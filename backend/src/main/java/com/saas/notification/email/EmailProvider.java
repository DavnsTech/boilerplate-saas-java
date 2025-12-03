package com.saas.notification.email;

import java.util.concurrent.CompletableFuture;

public interface EmailProvider {

    CompletableFuture<Boolean> sendAsync(EmailMessage message);

    String getProviderName();

    boolean isConfigured();
}

