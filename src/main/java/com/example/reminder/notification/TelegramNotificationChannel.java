package com.example.reminder.notification;

import com.example.reminder.config.AppProperties;
import com.example.reminder.domain.Reminder;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class TelegramNotificationChannel implements ReminderNotificationChannel {
    private final RestClient restClient;
    private final AppProperties properties;

    public TelegramNotificationChannel(RestClient.Builder builder, AppProperties properties) {
        this.properties = properties;
        this.restClient = builder.baseUrl(properties.getTelegram().getApiUrl()).build();
    }

    @Override
    public void send(Reminder reminder) {
        String token = properties.getTelegram().getBotToken();
        String chatId = reminder.getUser().getTelegramChatId();
        if (!StringUtils.hasText(token) || !StringUtils.hasText(chatId)) {
            return;
        }

        String text = "🔔 " + reminder.getTitle() + "\n\n" + reminder.getDescription();
        restClient.post()
                .uri("/bot{token}/sendMessage", token)
                .body(Map.of("chat_id", chatId, "text", text))
                .retrieve()
                .toBodilessEntity();
    }
}
