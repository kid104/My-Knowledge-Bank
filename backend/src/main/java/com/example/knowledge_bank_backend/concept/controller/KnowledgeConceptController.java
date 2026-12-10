package com.example.knowledge_bank_backend.concept.controller;
import com.example.knowledge_bank_backend.concept.dto.ConceptLinkRequest;
import com.example.knowledge_bank_backend.concept.service.ConceptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/workspaces/{workspaceId}/knowledge-items/{itemId}/concepts")
public class KnowledgeConceptController {
 private final ConceptService service;
 public KnowledgeConceptController(ConceptService service){this.service=service;}
 @GetMapping public List<Map<String,Object>> list(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.itemConcepts(workspaceId,itemId);}
 @PutMapping public List<Map<String,Object>> replace(@PathVariable Long workspaceId,@PathVariable Long itemId,@Valid @RequestBody ConceptLinkRequest r){return service.replaceItemConcepts(workspaceId,itemId,r);}
}
