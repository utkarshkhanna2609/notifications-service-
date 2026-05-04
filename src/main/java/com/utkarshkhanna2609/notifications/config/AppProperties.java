package com.utkarshkhanna2609.notifications.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String internalApiKey, Mail mail) {
    public record Mail(String from) {}
}
