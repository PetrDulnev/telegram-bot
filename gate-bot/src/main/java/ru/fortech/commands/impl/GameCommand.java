package ru.fortech.commands.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.fortech.commands.PaginatedCommand;
import ru.fortech.keyboard.KeyboardService;

import java.util.ArrayList;
import java.util.List;

@Component("/game")
@RequiredArgsConstructor
public class GameCommand implements PaginatedCommand {
    private final KeyboardService keyboardService;

    @Override
    public String getPageContent(int page) {
        return switch (page) {
            case 0 -> "Выбери соперника";
            case 1 -> "Выбери лигу";
            case 2 -> "Выбери команду";
            case 3 -> "Данные сохранены";
            default -> "Страница не найдена";
        };
    }

    @Override
    public InlineKeyboardMarkup createKeyboardForPage(int page) {
        List<List<InlineKeyboardButton>> centerButtons = getCenterButtonsForPage(page);
        return keyboardService.withOnlyBackRows(
                page,
                "game",
                centerButtons
        );
    }

    private List<List<InlineKeyboardButton>> getCenterButtonsForPage(int page) {
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        switch (page) {
            case 0:
                var keyboardData = List.of(
                        keyboardService.createButton("Мика", "game_opponent_mika"),
                        keyboardService.createButton("Зайнал", "game_opponent_zainal"),
                        keyboardService.createButton("Дамир", "game_opponent_damir"),
                        keyboardService.createButton("Петя", "game_opponent_petr")
                );

                addPage(keyboardData, 0);

                buttons.add(keyboardData);
                break;
            case 1:
                buttons.add(addPage(List.of(
                        keyboardService.createButton("Ла Лига", "game_league_laliga")
                ), 1));
                break;
            case 2:
                buttons.add(
                        addPage(List.of(
                                keyboardService.createButton("Барселона", "game_team_barcelona"),
                                keyboardService.createButton("Реал Мадрид", "game_team_realmadrid")), 2)
                );
                break;
        }

        return buttons;
    }

    private List<InlineKeyboardButton> addPage(List<InlineKeyboardButton> button, int pageNumber) {
        for (InlineKeyboardButton keyboardButton : button) {
            keyboardButton.setCallbackData(keyboardButton.getCallbackData() + "_" + pageNumber);
        }

        return button;
    }

    @Override
    public SendMessage execute(Long chatId, int page) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text(getPageContent(page))
                .replyMarkup(createKeyboardForPage(page))
                .build();
    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public SendMessage execute(Long chatId) {
        return execute(chatId, 0);
    }
}