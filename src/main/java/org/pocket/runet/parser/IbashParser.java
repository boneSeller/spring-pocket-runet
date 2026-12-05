package org.pocket.runet.parser;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.pocket.runet.model.ParseQuote;
import org.springframework.stereotype.Component;

@Component 
public class IbashParser {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String URL = "https://ibash.org.ru/";

    public List<ParseQuote> parseLatest() throws IOException {
        return parsePage(1);
    }

    public List<ParseQuote> parsePage(int page) throws IOException {
        Document doc = Jsoup.connect(URL + "?page=" + page).get();
        Elements cards = doc.select("div[data-controller=vote]");
        return cards.asList().stream()
                .map(card -> parseCard(card))
                .toList();
    }

    public Optional<ParseQuote> parseById(long id) throws IOException {
        try {
        Document doc = Jsoup.connect(URL + "quote/" + id).get();
        Element card = doc.selectFirst("div[data-controller=vote]");
        return Optional.ofNullable(card).map(el -> parseCard(id, el));
        } catch (HttpStatusException ex) {
            if (ex.getStatusCode() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }

    private ParseQuote parseCard(Element card) {
        var externalId = Long.parseLong(card.selectFirst("a[href^=/quote/]").text().replace("#", "").trim());
        return parseCard(externalId, card);
    }

    private ParseQuote parseCard(Long externalId, Element card) {
        var text = card.selectFirst("div.whitespace-pre-wrap").wholeText();
        var rating = Integer.parseInt(card.selectFirst("span[data-vote-target=rating]").text().trim());
        var publishedAtFormCard = card.selectFirst("div.text-xs.text-gray-500").text().trim();
        var publishedAt = LocalDateTime.parse(publishedAtFormCard, DATE_FORMATTER);

        return new ParseQuote(externalId, text, rating, publishedAt);
    }
}
