package org.pocket.runet.model;

import java.time.LocalDateTime;

public record QuoteResponse(
    Long externalId,
    String text,
    Integer rating,
    LocalDateTime publishedAt
) {
}
