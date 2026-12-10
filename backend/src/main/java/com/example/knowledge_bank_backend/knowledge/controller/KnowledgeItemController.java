package com.example.knowledge_bank_backend.knowledge.controller;
import com.example.knowledge_bank_backend.knowledge.dto.*;
import com.example.knowledge_bank_backend.knowledge.service.KnowledgeItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class KnowledgeItemController {
 private final KnowledgeItemService service;
 public KnowledgeItemController(KnowledgeItemService s){service=s;}
 @PostMapping("/knowledge-items") @ResponseStatus(HttpStatus.CREATED)
 public KnowledgeItemResponse create(@Valid @RequestBody KnowledgeItemRequest r){return service.create(r);}
 @GetMapping("/workspaces/{workspaceId}/knowledge-items")
 public List<KnowledgeItemResponse> list(@PathVariable Long workspaceId,@RequestParam(required=false) String query){return service.list(workspaceId,query);}
 @GetMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}")
 public KnowledgeItemResponse get(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.get(workspaceId,itemId);}
 @PutMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}")
 public KnowledgeItemResponse update(@PathVariable Long workspaceId,@PathVariable Long itemId,@Valid @RequestBody KnowledgeItemRequest r){return service.update(workspaceId,itemId,r);}
 @DeleteMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void archive(@PathVariable Long workspaceId,@PathVariable Long itemId){service.archive(workspaceId,itemId);}
}
