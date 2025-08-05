package ru.fortech.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.fortech.bot.ExampleBot;
import ru.fortech.keyboard.KeyboardService;
import ru.fortech.service.CommandService;

@Configuration
@RequiredArgsConstructor
public class BotConfig {
    @Value("${bot.name}")
    private  String name;
    @Value("${bot.token}")
    private  String token;
    private final CommandService commandService;
    private final KeyboardService keyboardService;

    @Bean
    public ExampleBot exampleBot() {
        return new ExampleBot(token, name, commandService, keyboardService);
    }

    @Bean
    public TelegramBotsApi telegramBotsApi(ExampleBot exampleBot) throws TelegramApiException {
        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(exampleBot);
        return api;
    }
}
