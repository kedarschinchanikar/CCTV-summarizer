package com.example.service;

import com.example.entity.Event;
import com.example.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class EventService {
    private static final long DEDUP_SECONDS = 10;

    @Autowired
    private EventRepository repository;

    public void saveEvent(Event newEvent) {

        Optional<Event> lastEvent =
                repository.findTopByVideoIdAndEventTypeOrderByTimestampDesc(
                        newEvent.getVideoId(),
                        newEvent.getEventType()
                );

        if (lastEvent.isPresent()) {
            Duration diff = Duration.between(
                    lastEvent.get().getTimestamp(),
                    newEvent.getTimestamp()
            );

            if (diff.getSeconds() < DEDUP_SECONDS) {
                return;
            }
        }

        repository.save(newEvent);
    }
}
