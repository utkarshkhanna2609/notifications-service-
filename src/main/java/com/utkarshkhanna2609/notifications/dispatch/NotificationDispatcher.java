package com.utkarshkhanna2609.notifications.dispatch;

import com.utkarshkhanna2609.notifications.api.EventDto;
import com.utkarshkhanna2609.notifications.config.AppProperties;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Component
public class NotificationDispatcher {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatcher.class);

    private final JavaMailSender mailSender;
    private final AppProperties props;

    public NotificationDispatcher(JavaMailSender mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    @PostConstruct
    void announce() {
        log.info("notifications_dispatcher_ready from={}", props.mail().from());
    }

    @Async
    public void handle(EventDto event) {
        switch (event.event()) {
            case "subscription.created" -> sendSubscriptionCreated(event.payload());
            case "invoice.paid"          -> sendInvoicePaid(event.payload());
            default -> log.warn("unhandled_event type={}", event.event());
        }
    }

    private void sendSubscriptionCreated(Map<String, Object> p) {
        String email = (String) p.get("email");
        String plan = (String) p.get("plan");
        if (email == null || plan == null) {
            log.warn("subscription_created_missing_fields payload={}", p);
            return;
        }
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(props.mail().from());
        msg.setTo(email);
        msg.setSubject("Welcome to the " + plan + " plan");
        msg.setText("Thanks for subscribing! Your " + plan + " plan is active.");
        send(msg, email, "subscription.created");
    }

    private void sendInvoicePaid(Map<String, Object> p) {
        String userId = (String) p.get("user_id");
        Object amount = p.get("amount_cents");
        log.info("invoice_paid_dispatch user_id={} amount={}", userId, amount);
        // In a real system we'd look up the email via identity-service before sending.
    }

    private void send(SimpleMailMessage msg, String to, String type) {
        try {
            mailSender.send(msg);
            log.info("email_sent type={} to={}", type, to);
        } catch (Exception ex) {
            log.error("email_send_failed type={} to={} error={}", type, to, ex.getMessage());
        }
    }
}

@Configuration
@EnableAsync
class AsyncConfig {
}
