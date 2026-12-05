package org.pocket.runet.mapper;

import org.pocket.runet.entity.Quote;
import org.pocket.runet.model.ParseQuote;
import org.pocket.runet.model.QuoteResponse;

public class QuoteMapper {

    public static Quote toEntity(ParseQuote parsedQuote) {
        Quote entity = new Quote();
        entity.setExternalId(parsedQuote.externalId());
        entity.setText(parsedQuote.text());
        entity.setPublishedAt(parsedQuote.publishedAt());
        entity.setRating(parsedQuote.rating());
        return entity;
    }

    public static QuoteResponse toResponse(Quote quote) {
        return new QuoteResponse(
                quote.getExternalId(),
                quote.getText(),
                quote.getRating(),
                quote.getPublishedAt());
    }
}
