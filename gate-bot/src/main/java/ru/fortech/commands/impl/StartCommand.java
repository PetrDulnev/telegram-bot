package ru.fortech.commands.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import ru.fortech.commands.Command;

@Component("/start")
public class StartCommand implements Command {

    @Override
    public String getName() {
        return "/start";
    }

    @Override
    public String getDescription() {
        return "Начало работы с ботом";
    }

    @Override
    public SendMessage execute(Long chatId) {
        return SendMessage.builder()
                .chatId(chatId)
                .text("Привет я бот для игры в FC25, Здесь ты можешь выбрать соперника и команду, а потом сразиться с ним. Для начала игры напиши /game")
                .build();
    }
}