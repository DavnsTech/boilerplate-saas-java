package com.saas.notification.email;

import java.util.List;
import java.util.Map;

public record EmailMessage(
    String to,
    String subject,
    String body,
    boolean html,
    String from,
    String replyTo,
    List<String> cc,
    List<String> bcc,
    Map<String, String> headers,
    List<Attachment> attachments
) {
    public record Attachment(String filename, byte[] content, String contentType) {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String to;
        private String subject;
        private String body;
        private boolean html = true;
        private String from;
        private String replyTo;
        private List<String> cc;
        private List<String> bcc;
        private Map<String, String> headers;
        private List<Attachment> attachments;

        public Builder to(String to) { this.to = to; return this; }
        public Builder subject(String subject) { this.subject = subject; return this; }
        public Builder body(String body) { this.body = body; return this; }
        public Builder html(boolean html) { this.html = html; return this; }
        public Builder from(String from) { this.from = from; return this; }
        public Builder replyTo(String replyTo) { this.replyTo = replyTo; return this; }
        public Builder cc(List<String> cc) { this.cc = cc; return this; }
        public Builder bcc(List<String> bcc) { this.bcc = bcc; return this; }
        public Builder headers(Map<String, String> headers) { this.headers = headers; return this; }
        public Builder attachments(List<Attachment> attachments) { this.attachments = attachments; return this; }

        public EmailMessage build() {
            return new EmailMessage(to, subject, body, html, from, replyTo, cc, bcc, headers, attachments);
        }
    }
}

