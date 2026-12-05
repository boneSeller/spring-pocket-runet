package org.pocket.runet.controller;

import org.pocket.runet.service.QuoteEventConsumer;
import org.pocket.runet.service.QuoteEventProducer;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.pocket.runet.mapper.QuoteMapper;
import org.pocket.runet.model.QuoteResponse;
import org.pocket.runet.service.QuoteService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/quotes")
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService quoteService;
    private final QuoteEventConsumer quoteEventConsumer;
    private final QuoteEventProducer quoteEventProducer;

    @GetMapping
    public Page<QuoteResponse> getPages(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return quoteService.getQuotesPage(page, size).map(QuoteMapper::toResponse);
    }

    @GetMapping("/{externalId}")
    public ResponseEntity<QuoteResponse> getQuoteByExternalId(@PathVariable Long externalId) {
        return quoteService.getByExternalId(externalId)
                .map(QuoteMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/sync")
    public List<QuoteResponse> syncPage(@RequestParam(defaultValue = "1") int page) {
        return quoteService.fetchAndSavePage(page)
                .stream()
                .map(QuoteMapper::toResponse)
                .toList();
    }

    @GetMapping("/stats/missed")
    public long getMissedMessagesCount() {
        return quoteEventConsumer.getMissedMessagesCount().get();
    }

    @PostMapping("/test-gap")
    public void skipGap(@RequestParam(defaultValue = "3") long skip) {
        quoteEventProducer.simulateGap(skip);
    }
}
