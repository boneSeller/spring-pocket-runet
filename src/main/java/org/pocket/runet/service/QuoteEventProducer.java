package org.pocket.runet.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pocket.runet.model.QuoteEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuoteEventProducer {

    private final KafkaTemplate<String, QuoteEvent> kafkaTemplate;
    private final AtomicLong sequenceGenerator = new AtomicLong(0);

    public void sendQuoteViewed(Long chatId, Long quoteExternalId, String action) {
        long sequence = sequenceGenerator.incrementAndGet();
        QuoteEvent quoteEvent = new QuoteEvent(sequence, chatId, quoteExternalId, action, LocalDateTime.now());
        kafkaTemplate.send("quote-events", "global", quoteEvent);
    }

    public void simulateGap(Long skip) {
        sequenceGenerator.addAndGet(skip);
    }
}
