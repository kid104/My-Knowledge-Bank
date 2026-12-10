package com.example.knowledge_bank_backend.tag.controller;

import com.example.knowledge_bank_backend.tag.dto.TagRequest;
import com.example.knowledge_bank_backend.tag.dto.TagResponse;
import com.example.knowledge_bank_backend.tag.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/api/workspaces/{workspaceId}/tags")
    public List<TagResponse> list(@PathVariable Long workspaceId) {
        return tagService.list(workspaceId);
    }

    @PostMapping("/api/workspaces/{workspaceId}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse create(@PathVariable Long workspaceId,
                              @Valid @RequestBody TagRequest request) {
        return tagService.create(workspaceId, request);
    }

    @PutMapping("/api/tags/{tagId}")
    public TagResponse update(@PathVariable Long tagId,
                              @Valid @RequestBody TagRequest request) {
        return tagService.update(tagId, request);
    }

    @DeleteMapping("/api/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable Long tagId) {
        tagService.archive(tagId);
    }
}
