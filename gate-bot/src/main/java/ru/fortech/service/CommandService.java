package ru.fortech.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.fortech.commands.Command;
import ru.fortech.commands.PaginatedCommand;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommandService {
    private final Map<String, Command> commandMap;
    private final Map<String, PaginatedCommand> paginatedCommandMap;

    public SendMessage executeCommand(Message message) {
        String commandText = message.getText().split(" ")[0];
        Command command = commandMap.get(commandText);
        return command.execute(message.getChatId());
    }

    public String getPageContent(String commandName, int page) {
        PaginatedCommand command = paginatedCommandMap.get("/" + commandName);
        if (command != null) {
            return command.getPageContent(page);
        }
        return "Страница не найдена";
    }

    public InlineKeyboardMarkup getKeyboardForPage(String commandName, int page) {
        PaginatedCommand command = paginatedCommandMap.get("/" + commandName);
        if (command != null) {
            return command.createKeyboardForPage(page);
        }
        return null;
    }
}