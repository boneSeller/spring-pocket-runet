package org.pocket.runet.service;

import lombok.extern.slf4j.Slf4j;
import org.pocket.runet.entity.Quote;
import org.pocket.runet.mapper.TelegramUserMapper;
import org.pocket.runet.model.QuoteEvent;
import org.pocket.runet.repository.QuoteRepository;
import org.pocket.runet.repository.TelegramUserRepository;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class BotService {

    private final TelegramClient telegramClient;
    private final TelegramUserRepository telegramUserRepository;
    private final QuoteRepository quoteRepository;
    private final QuoteService quoteService;
    private final QuoteEventProducer quoteEventProducer;

    @Transactional
    public void handleUpdate(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            if (text.equals("/start")) {
                var user = telegramUserRepository.findByChatId(update.getMessage().getChatId())
                        .orElseGet(() -> telegramUserRepository.save(TelegramUserMapper.toEntity(update)));

                Quote quote = quoteRepository.findFirstByOrderByExternalIdDesc()
                        .orElseGet(() -> quoteService.fetchAndSavePage(1).stream()
                                .findFirst()
                                .orElse(user.getCurrentQuote()));

                user.setCurrentQuote(quote);
                telegramUserRepository.save(user);

                quoteEventProducer.sendQuoteViewed(chatId, quote.getExternalId(), "/start");
                sendText(chatId, quote.getText());
            }
        }
        if (update.hasCallbackQuery()) {
            var call = new AnswerCallbackQuery(update.getCallbackQuery().getId());
            executeMessage(update.getCallbackQuery().getMessage().getChatId(), call);

            var user = telegramUserRepository.findByChatId(update.getCallbackQuery().getMessage().getChatId());

            user.ifPresent(telegramUser -> {
                Quote quote = null;
                if (update.getCallbackQuery().getData().equals("NEXT")) {
                    var nextPage = (int) (quoteRepository.count() / 40) + 1;
                    quote = quoteRepository.findFirstByExternalIdLessThanOrderByExternalIdDesc(telegramUser.getCurrentQuote().getExternalId())
                            .orElseGet(() -> quoteService.fetchAndSavePage(nextPage).stream()
                                    .findFirst()
                                    .orElse(telegramUser.getCurrentQuote()));
                    quoteEventProducer.sendQuoteViewed(update.getCallbackQuery().getMessage().getChatId(), quote.getExternalId(), "NEXT");

                }
                if (update.getCallbackQuery().getData().equals("PREV")) {
                    quote = quoteRepository.findFirstByExternalIdGreaterThanOrderByExternalIdAsc(telegramUser.getCurrentQuote().getExternalId())
                            .orElse(telegramUser.getCurrentQuote());
                    quoteEventProducer.sendQuoteViewed(update.getCallbackQuery().getMessage().getChatId(), quote.getExternalId(), "PERV");
                }
                var currentQuote = telegramUser.getCurrentQuote();
                if (quote == null || Objects.equals(quote.getId(), currentQuote.getId())) {
                    return;
                }
                telegramUser.setCurrentQuote(quote);
                telegramUserRepository.save(telegramUser);
                editTextMessage(update.getCallbackQuery().getMessage().getChatId(), quote.getText(), update.getCallbackQuery().getMessage().getMessageId());
            });
        }
    }

    private void editTextMessage(Long chatId, String text, Integer messageId) {
        var message = EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(text)
                .replyMarkup(buildMarkup())
                .build();
        executeMessage(chatId, message);
    }

    private void sendText(Long chatId, String text) {
        var message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(buildMarkup())
                .build();
        executeMessage(chatId, message);
    }

    private void executeMessage(Long chatId, BotApiMethod message) {
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException ex) {
            log.error("Ошибка при отправке сообщения пользователю {}", chatId, ex);
        }
    }

    private InlineKeyboardMarkup buildMarkup() {
        var buttonPrev = InlineKeyboardButton.builder()
                .text("Назад")
                .callbackData("PREV")
                .build();
        var buttonNext = InlineKeyboardButton.builder()
                .text("Вперед")
                .callbackData("NEXT")
                .build();
        var row = List.of(buttonPrev, buttonNext);
        var inlineRow = List.of(new InlineKeyboardRow(row));
        return new InlineKeyboardMarkup(inlineRow);
    }
}
