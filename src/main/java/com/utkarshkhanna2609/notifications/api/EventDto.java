package com.utkarshkhanna2609.notifications.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record EventDto(
        @NotBlank String event,
        @NotNull Map<String, Object> payload
) {}
