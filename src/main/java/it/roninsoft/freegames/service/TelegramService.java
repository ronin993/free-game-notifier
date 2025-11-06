package it.roninsoft.freegames.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class TelegramService {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.chat.id}")
    private String chatId;

    private final WebClient webClient = WebClient.create("https://api.telegram.org");

    public void sendMessage(String text) {
        send(text, null);
    }

    public void sendMarkDownMessage(String text) {
        send(text, "Markdown");
    }

    private void send(final String text, final String parseMode) {
        String url = String.format("/bot%s/sendMessage", botToken);
        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("text", text);

        if(parseMode != null)
            body.put("parse_mode", parseMode);

        webClient.post()
                .uri(url)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe();
    }
}
