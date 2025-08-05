package ru.fortech.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public interface Command {
    String getName();

    String getDescription();

    SendMessage execute(Long chatId);

}