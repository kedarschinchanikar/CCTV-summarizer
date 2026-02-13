package com.example.controller;

import com.example.entity.Video;
import com.example.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController{
    private final VideoRepository videoRepo;

    @PostMapping("/upload")
    public Video upload(@RequestParam String path) {
        Video v = new Video();
        v.setPath(path);
        v.setUploadedAt(LocalDateTime.now());
        return videoRepo.save(v);
    }
}
