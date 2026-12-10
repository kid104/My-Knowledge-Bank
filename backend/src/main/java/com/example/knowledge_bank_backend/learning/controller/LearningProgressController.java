package com.example.knowledge_bank_backend.learning.controller;
import com.example.knowledge_bank_backend.learning.service.LearningService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api")
public class LearningProgressController {
 private final LearningService service;
 public LearningProgressController(LearningService service){this.service=service;}
 @PutMapping("/lessons/{lessonId}/progress/users/{userId}")
 public Object update(@PathVariable long lessonId,@PathVariable long userId,@RequestBody Map<String,Object>b){return service.updateProgress(lessonId,userId,b);}
 @GetMapping("/users/{userId}/lesson-progress")
 public Object list(@PathVariable long userId){return service.progress(userId);}
 @PutMapping("/lessons/{lessonId}/knowledge-items")
 public Object setItems(@PathVariable long lessonId,@RequestBody Map<String,Object>b){service.setLessonItems(lessonId,b);return service.lessonItems(lessonId);}
 @GetMapping("/lessons/{lessonId}/knowledge-items")
 public Object items(@PathVariable long lessonId){return service.lessonItems(lessonId);}
}
