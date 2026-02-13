package com.example.controller;

import com.example.dto.EventRequest;
import com.example.entity.Event;
import com.example.repository.EventRepository;
import com.example.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;
    private final EventRepository eventRepo;

    @PostMapping
    public ResponseEntity<String> save(@RequestBody EventRequest request) {

        Event event = new Event();
        event.setVideoId(request.getVideoId());
        event.setEventType(request.getEventType());
        event.setConfidence(request.getConfidence());
        event.setTimestamp(LocalDateTime.parse(request.getTimestamp()));

        eventService.saveEvent(event);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Event saved successfully");
    }




    @GetMapping
    public List<Event> all() {
        return eventRepo.findAll();
    }
}
