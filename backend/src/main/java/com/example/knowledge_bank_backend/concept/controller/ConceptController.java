package com.example.knowledge_bank_backend.concept.controller;
import com.example.knowledge_bank_backend.concept.dto.*;
import com.example.knowledge_bank_backend.concept.service.ConceptService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/workspaces/{workspaceId}/concepts")
public class ConceptController {
 private final ConceptService service;
 public ConceptController(ConceptService service){this.service=service;}
 @GetMapping public List<Map<String,Object>> list(@PathVariable Long workspaceId){return service.list(workspaceId);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> create(@PathVariable Long workspaceId,@Valid @RequestBody ConceptRequest r){return service.create(workspaceId,r);}
 @DeleteMapping("/{conceptId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void archive(@PathVariable Long workspaceId,@PathVariable Long conceptId){service.archive(workspaceId,conceptId);}
 @GetMapping("/{conceptId}/relationships")
 public List<Map<String,Object>> relationships(@PathVariable Long workspaceId,@PathVariable Long conceptId){return service.relationships(workspaceId,conceptId);}
 @PostMapping("/relationships") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> addRelationship(@PathVariable Long workspaceId,@Valid @RequestBody ConceptRelationshipRequest r){return service.addRelationship(workspaceId,r);}
 @DeleteMapping("/relationships/{relationshipId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void deleteRelationship(@PathVariable Long workspaceId,@PathVariable Long relationshipId){service.deleteRelationship(workspaceId,relationshipId);}
}
