package com.example.knowledge_bank_backend.subject.controller;

import com.example.knowledge_bank_backend.subject.dto.SubjectRequest;
import com.example.knowledge_bank_backend.subject.dto.SubjectResponse;
import com.example.knowledge_bank_backend.subject.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping("/api/workspaces/{workspaceId}/subjects")
    public List<SubjectResponse> list(@PathVariable Long workspaceId) {
        return subjectService.list(workspaceId);
    }

    @PostMapping("/api/workspaces/{workspaceId}/subjects")
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse create(@PathVariable Long workspaceId,
                                  @Valid @RequestBody SubjectRequest request) {
        return subjectService.create(workspaceId, request);
    }

    @PutMapping("/api/subjects/{subjectId}")
    public SubjectResponse update(@PathVariable Long subjectId,
                                  @Valid @RequestBody SubjectRequest request) {
        return subjectService.update(subjectId, request);
    }

    @DeleteMapping("/api/subjects/{subjectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable Long subjectId) {
        subjectService.archive(subjectId);
    }
}
