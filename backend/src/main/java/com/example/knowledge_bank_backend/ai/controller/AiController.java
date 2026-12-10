package com.example.knowledge_bank_backend.ai.controller;
import com.example.knowledge_bank_backend.ai.service.AiService;
import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api") public class AiController {
 private final AiService service; public AiController(AiService service){this.service=service;}
 @PostMapping("/workspaces/{workspaceId}/ai/conversations") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> createConversation(@PathVariable long workspaceId,@RequestBody Map<String,Object> body){return service.createConversation(workspaceId,body);}
 @GetMapping("/workspaces/{workspaceId}/ai/conversations") public List<Map<String,Object>> conversations(@PathVariable long workspaceId,@RequestParam long userId){return service.conversations(workspaceId,userId);}
 @GetMapping("/ai/conversations/{conversationId}/messages") public List<Map<String,Object>> messages(@PathVariable long conversationId,@RequestParam long userId){return service.messages(conversationId,userId);}
 @PostMapping("/ai/conversations/{conversationId}/messages") public Map<String,Object> sendMessage(@PathVariable long conversationId,@RequestBody Map<String,Object> body){return service.sendMessage(conversationId,body);}
 @PostMapping("/workspaces/{workspaceId}/ai/generations") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> generate(@PathVariable long workspaceId,@RequestBody Map<String,Object> body){return service.generate(workspaceId,body);}
 @GetMapping("/workspaces/{workspaceId}/ai/generations") public List<Map<String,Object>> list(@PathVariable long workspaceId){return service.list(workspaceId);}
 @GetMapping("/ai/generations/{generationId}") public Map<String,Object> get(@PathVariable long generationId){return service.getGeneration(generationId);}
 @PostMapping("/ai/generations/{generationId}/approve") public Map<String,Object> approve(@PathVariable long generationId,@RequestBody(required=false) Map<String,Object> body){return service.approve(generationId,body==null?Map.of():body);}
 @PostMapping("/ai/generations/{generationId}/reject") public Map<String,Object> reject(@PathVariable long generationId){return service.reject(generationId);}
}
