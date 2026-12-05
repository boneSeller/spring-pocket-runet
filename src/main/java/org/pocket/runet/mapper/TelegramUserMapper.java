package org.pocket.runet.mapper;

import org.pocket.runet.entity.TelegramUser;
import org.telegram.telegrambots.meta.api.objects.Update;

public class TelegramUserMapper {

        public static TelegramUser toEntity(Update update) {
        TelegramUser entity = new TelegramUser(); 
        entity.setChatId(update.getMessage().getChatId());
        entity.setFirstName(update.getMessage().getChat().getFirstName());
        entity.setUsername(update.getMessage().getChat().getUserName());
        return entity;
    }
}
