package org.pocket.runet.model;

import java.time.LocalDateTime;

public record QuoteEvent(
        Long sequenceId,
        Long chatId,
        Long quoteExternalId,
        String action,
        LocalDateTime timestamp
) {
}
