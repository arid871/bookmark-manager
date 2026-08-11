package com.arid871.bookmark_manager.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookmarkEventProducer {

    private static final String TOPIC = "bookmark-events";

    private final KafkaTemplate<Object, Object> kafkaTemplate;

    @Autowired
    public BookmarkEventProducer(KafkaTemplate<Object, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishBookmarkCreated(String bookmarkTitle) {
        String message = "Bookmark created: " + bookmarkTitle;
        kafkaTemplate.send(TOPIC, message);
    }
}