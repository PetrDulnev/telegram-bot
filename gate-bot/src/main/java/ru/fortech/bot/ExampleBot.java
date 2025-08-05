package ru.fortech.bot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.fortech.keyboard.KeyboardService;
import ru.fortech.service.CommandService;

@Component
@Slf4j
public class ExampleBot extends TelegramLongPollingBot {

    private final String botName;
    private final CommandService commandService;
    private final KeyboardService keyboardService;

    public ExampleBot(String token, String botName, CommandService commandService, KeyboardService keyboardService) {
        super(token);
        this.botName = botName;
        this.commandService = commandService;
        this.keyboardService = keyboardService;
        log.info("bot name = {}", botName);
    }

    @Override
    public String getBotUsername() {
        return botName;
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
            } else if (update.hasMessage() && update.getMessage().hasText()) {
                handleMessage(update.getMessage());
            }
        } catch (Exception e) {
            log.error("Ошибка обработки обновления", e);
        }
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) throws TelegramApiException {
        String data = callbackQuery.getData();
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        String commandName = data.split("_")[0];

        if (data.contains("prev_")) {
            int newPage = Integer.parseInt(data.split("_")[2]);
            updateMessage(chatId, messageId, newPage, commandName);
        } else if (data.contains("next_")) {
            int newPage = Integer.parseInt(data.split("_")[2]) + 1;
            updateMessage(chatId, messageId, newPage, commandName);
        } else {
            var pageNumber = data.split("_").length;
            int newPage = Integer.parseInt(data.split("_")[pageNumber-1]) + 1;
            updateMessageWithChooseOption(chatId, messageId, newPage, commandName);
        }

        AnswerCallbackQuery answer = new AnswerCallbackQuery(callbackQuery.getId());
        execute(answer);
    }

    private void updateMessage(Long chatId, Integer messageId, int newPage, String commandName)
            throws TelegramApiException {

        String pageContent = commandService.getPageContent(commandName, newPage);
        InlineKeyboardMarkup keyboard = commandService.getKeyboardForPage(commandName, newPage);

        EditMessageText editMessage = EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(pageContent)
                .replyMarkup(keyboard)
                .build();

        execute(editMessage);
    }

    private void updateMessageWithChooseOption(Long chatId, Integer messageId, int newPage, String commandName)
            throws TelegramApiException {

        String pageContent = commandService.getPageContent(commandName, newPage);
        InlineKeyboardMarkup keyboard = commandService.getKeyboardForPage(commandName, newPage);

        EditMessageText editMessage = EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(pageContent)
                .replyMarkup(keyboard)
                .build();

        execute(editMessage);
    }

    private void handleMessage(Message message) throws TelegramApiException {
        String text = message.getText();
        Long chatId = message.getChatId();

        if (text.startsWith("/")) {
            try {
                SendMessage response = commandService.executeCommand(message);
                execute(response);
            } catch (Exception e) {
                log.error("Ошибка выполнения команды: {}", text, e);
                execute(SendMessage.builder()
                        .chatId(chatId.toString())
                        .text("❌ Ошибка выполнения команды")
                        .build());
            }
        }
    }
}