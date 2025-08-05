package ru.fortech.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

public interface PaginatedCommand extends Command {

    InlineKeyboardMarkup createKeyboardForPage(int page);

    SendMessage execute(Long chatId, int page);

    String getPageContent(int page);
}
