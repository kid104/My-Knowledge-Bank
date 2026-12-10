package com.example.knowledge_bank_backend.topic.controller;

import com.example.knowledge_bank_backend.topic.dto.TopicRequest;
import com.example.knowledge_bank_backend.topic.dto.TopicResponse;
import com.example.knowledge_bank_backend.topic.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @GetMapping("/api/subjects/{subjectId}/topics")
    public List<TopicResponse> list(@PathVariable Long subjectId) {
        return topicService.list(subjectId);
    }

    @PostMapping("/api/subjects/{subjectId}/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public TopicResponse create(@PathVariable Long subjectId,
                                @Valid @RequestBody TopicRequest request) {
        return topicService.create(subjectId, request);
    }

    @PutMapping("/api/topics/{topicId}")
    public TopicResponse update(@PathVariable Long topicId,
                                @Valid @RequestBody TopicRequest request) {
        return topicService.update(topicId, request);
    }

    @DeleteMapping("/api/topics/{topicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable Long topicId) {
        topicService.archive(topicId);
    }
}
