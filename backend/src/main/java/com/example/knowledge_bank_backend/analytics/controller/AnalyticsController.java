package com.example.knowledge_bank_backend.analytics.controller;
import com.example.knowledge_bank_backend.analytics.service.AnalyticsService;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/analytics") public class AnalyticsController{private final AnalyticsService s;public AnalyticsController(AnalyticsService s){this.s=s;}
@PostMapping("/sessions") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> start(@RequestBody Map<String,Object>b){return s.start(b);}
@PostMapping("/sessions/{sessionId}/finish") public Map<String,Object> finish(@PathVariable long sessionId){return s.finish(sessionId);}
@GetMapping("/workspaces/{workspaceId}/users/{userId}/sessions") public List<Map<String,Object>> sessions(@PathVariable long workspaceId,@PathVariable long userId){return s.sessions(workspaceId,userId);}
@GetMapping("/workspaces/{workspaceId}/users/{userId}/summary") public Map<String,Object> summary(@PathVariable long workspaceId,@PathVariable long userId){return s.summary(workspaceId,userId);}
@PostMapping("/goals") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> goal(@RequestBody Map<String,Object>b){return s.goal(b);}
@GetMapping("/workspaces/{workspaceId}/users/{userId}/goals") public List<Map<String,Object>> goals(@PathVariable long workspaceId,@PathVariable long userId){return s.goals(workspaceId,userId);}}
