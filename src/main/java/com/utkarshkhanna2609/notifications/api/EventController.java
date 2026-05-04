package com.utkarshkhanna2609.notifications.api;

import com.utkarshkhanna2609.notifications.dispatch.NotificationDispatcher;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint for service-to-service events. Auth enforced upstream by
 * {@code InternalApiKeyFilter}, so by the time we reach this handler we know
 * the caller presented the shared INTERNAL_API_KEY.
 */
@RestController
@RequestMapping("/internal")
public class EventController {

    private static final Logger log = LoggerFactory.getLogger(EventController.class);
    private final NotificationDispatcher dispatcher;

    public EventController(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> ingest(@Valid @RequestBody EventDto event) {
        log.info("event_received type={}", event.event());
        dispatcher.handle(event);
        return ResponseEntity.accepted().body(Map.of("status", "queued"));
    }
}
