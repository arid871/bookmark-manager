package com.arid871.bookmark_manager.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BookmarkEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(BookmarkEventConsumer.class);

    @KafkaListener(topics = "bookmark-events", groupId = "bookmark-manager-group")
    public void consume(String message) {
        logger.info("Received Kafka event: {}", message);
    }
}