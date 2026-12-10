package com.example.knowledge_bank_backend.learning.controller;

import com.example.knowledge_bank_backend.learning.service.LearningService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LearningController {
    private final LearningService service;
    public LearningController(LearningService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/learning-paths")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> createPath(@PathVariable long workspaceId, @RequestBody Map<String,Object> body) {
        return service.createPath(workspaceId, body);
    }
    @GetMapping("/workspaces/{workspaceId}/learning-paths")
    public Object paths(@PathVariable long workspaceId) { return service.paths(workspaceId); }
    @GetMapping("/workspaces/{workspaceId}/learning-paths/{pathId}")
    public Object path(@PathVariable long workspaceId,@PathVariable long pathId) { return service.path(workspaceId,pathId); }
    @PutMapping("/workspaces/{workspaceId}/learning-paths/{pathId}")
    public Object updatePath(@PathVariable long workspaceId,@PathVariable long pathId,@RequestBody Map<String,Object> body) { return service.updatePath(workspaceId,pathId,body); }
    @DeleteMapping("/workspaces/{workspaceId}/learning-paths/{pathId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archivePath(@PathVariable long workspaceId,@PathVariable long pathId) { service.archivePath(workspaceId,pathId); }

    @PostMapping("/workspaces/{workspaceId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public Object createLesson(@PathVariable long workspaceId,@RequestBody Map<String,Object> body) { return service.createLesson(workspaceId,body); }
    @GetMapping("/workspaces/{workspaceId}/lessons")
    public Object lessons(@PathVariable long workspaceId) { return service.lessons(workspaceId); }
    @GetMapping("/workspaces/{workspaceId}/lessons/{lessonId}")
    public Object lesson(@PathVariable long workspaceId,@PathVariable long lessonId) { return service.lesson(workspaceId,lessonId); }
    @PutMapping("/workspaces/{workspaceId}/lessons/{lessonId}")
    public Object updateLesson(@PathVariable long workspaceId,@PathVariable long lessonId,@RequestBody Map<String,Object> body) { return service.updateLesson(workspaceId,lessonId,body); }
    @DeleteMapping("/workspaces/{workspaceId}/lessons/{lessonId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archiveLesson(@PathVariable long workspaceId,@PathVariable long lessonId) { service.archiveLesson(workspaceId,lessonId); }

    @PutMapping("/learning-paths/{pathId}/lessons")
    public Object setPathLessons(@PathVariable long pathId,@RequestBody Map<String,Object> body) { return service.setPathLessons(pathId,body); }
    @GetMapping("/learning-paths/{pathId}/lessons")
    public Object pathLessons(@PathVariable long pathId) { return service.pathLessons(pathId); }

    @PostMapping("/lessons/{lessonId}/blocks")
    @ResponseStatus(HttpStatus.CREATED)
    public Object addBlock(@PathVariable long lessonId,@RequestBody Map<String,Object> body) { return service.addBlock(lessonId,body); }
    @GetMapping("/lessons/{lessonId}/blocks")
    public Object blocks(@PathVariable long lessonId) { return service.blocks(lessonId); }
    @PutMapping("/lessons/{lessonId}/blocks/{blockId}")
    public Object updateBlock(@PathVariable long lessonId,@PathVariable long blockId,@RequestBody Map<String,Object> body) { return service.updateBlock(lessonId,blockId,body); }
    @DeleteMapping("/lessons/{lessonId}/blocks/{blockId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBlock(@PathVariable long lessonId,@PathVariable long blockId) { service.deleteBlock(lessonId,blockId); }

}
