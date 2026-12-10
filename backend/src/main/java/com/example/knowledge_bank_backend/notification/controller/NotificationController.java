package com.example.knowledge_bank_backend.notification.controller;
import com.example.knowledge_bank_backend.notification.service.NotificationService;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/notifications") public class NotificationController{private final NotificationService s;public NotificationController(NotificationService s){this.s=s;}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@RequestBody Map<String,Object>b){return s.create(b);}
@GetMapping("/workspaces/{workspaceId}/users/{userId}") public List<Map<String,Object>> list(@PathVariable long workspaceId,@PathVariable long userId,@RequestParam(defaultValue="false") boolean unreadOnly){return s.list(workspaceId,userId,unreadOnly);}
@PostMapping("/{notificationId}/read") public Map<String,Object> read(@PathVariable long notificationId){return s.read(notificationId);}
@PostMapping("/workspaces/{workspaceId}/users/{userId}/read-all") public Map<String,Integer> readAll(@PathVariable long workspaceId,@PathVariable long userId){return Map.of("updated",s.readAll(workspaceId,userId));}}
