package ru.fortech.keyboard;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class KeyboardService {

    public InlineKeyboardMarkup createNavigationKeyboard(int currentPage, int totalPages) {
        return createKeyboard(
                currentPage,
                totalPages,
                "nav",
                Collections.emptyList()
        );
    }

    public InlineKeyboardMarkup createKeyboard(
            int currentPage,
            int totalPages,
            String callbackPrefix,
            List<List<InlineKeyboardButton>> centerButtons
    ) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        if (centerButtons != null && !centerButtons.isEmpty()) {
            rows.addAll(centerButtons);
        }

        List<InlineKeyboardButton> navRow = createNavigationRow(currentPage, totalPages, callbackPrefix);
        if (!navRow.isEmpty()) {
            rows.add(navRow);
        }

        markup.setKeyboard(rows);
        return markup;
    }

    public InlineKeyboardMarkup withOnlyBackRows(
            int currentPage,
            String callbackPrefix,
            List<List<InlineKeyboardButton>> centerButtons
    ) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        if (centerButtons != null && !centerButtons.isEmpty()) {
            rows.addAll(centerButtons);
        }

        List<InlineKeyboardButton> navRow = createOnlyBackArrow(currentPage, callbackPrefix);
        if (!navRow.isEmpty()) {
            rows.add(navRow);
        }

        markup.setKeyboard(rows);
        return markup;
    }


    private List<InlineKeyboardButton> createNavigationRow(int currentPage, int totalPages, String prefix) {
        List<InlineKeyboardButton> row = new ArrayList<>();

        if (currentPage > 0) {
            row.add(createButton("← Назад", prefix + "_prev_" + (currentPage - 1)));
        }

        if (currentPage < totalPages - 1) {
            row.add(createButton("Далее →", prefix + "_next_" + (currentPage + 1)));
        }

        return row;
    }

    public InlineKeyboardButton createButton(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        return button;
    }

    private List<InlineKeyboardButton> createOnlyBackArrow(int currentPage, String prefix) {
        List<InlineKeyboardButton> row = new ArrayList<>();

        if (currentPage > 0) {
            row.add(createButton("← Назад", prefix + "_prev_" + (currentPage - 1)));
        }

        return row;
    }
}