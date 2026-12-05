package org.pocket.runet.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pocket.runet.model.QuoteEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
@Slf4j
@Getter
public class QuoteEventConsumer {

    private final AtomicLong lastReceivedSeq = new AtomicLong(0);
    private final AtomicLong missedMessagesCount = new AtomicLong(0);

    @KafkaListener(topics = "quote-events", groupId = "${spring.kafka.consumer.group-id}")
    public void countEvents(QuoteEvent event) {
        log.info("Получено событие из Kafka: {}", event);
        long currentSeq = event.sequenceId();
        long lastSeq = lastReceivedSeq.get();

        if (lastSeq == 0) {
            lastReceivedSeq.set(currentSeq);

            return;
        }

        if (currentSeq < lastSeq) {
            log.warn("Duplicate or out-of-order message: current={}, last={}", currentSeq, lastSeq);
        }

        if (currentSeq > lastSeq + 1) {
            long missed = currentSeq - lastSeq - 1;
            missedMessagesCount.addAndGet(missed);
            log.warn("Было пропущено столько сообщнией: {}", missed);
        }
        lastReceivedSeq.set(currentSeq);
    }
}
