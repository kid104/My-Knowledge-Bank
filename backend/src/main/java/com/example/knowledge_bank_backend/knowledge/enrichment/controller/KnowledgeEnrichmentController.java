package com.example.knowledge_bank_backend.knowledge.enrichment.controller;
import com.example.knowledge_bank_backend.knowledge.enrichment.dto.*;
import com.example.knowledge_bank_backend.knowledge.enrichment.service.KnowledgeEnrichmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/knowledge-items/{itemId}")
public class KnowledgeEnrichmentController {
 private final KnowledgeEnrichmentService service;
 public KnowledgeEnrichmentController(KnowledgeEnrichmentService service){this.service=service;}

 @GetMapping("/sources") public List<Map<String,Object>> sources(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.sources(workspaceId,itemId);}
 @PostMapping("/sources") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> addSource(@PathVariable Long workspaceId,@PathVariable Long itemId,@Valid @RequestBody SourceRequest r){return service.addSource(workspaceId,itemId,r);}
 @DeleteMapping("/sources/{sourceId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void deleteSource(@PathVariable Long workspaceId,@PathVariable Long itemId,@PathVariable Long sourceId){service.deleteSource(workspaceId,itemId,sourceId);}

 @GetMapping("/attachments") public List<Map<String,Object>> attachments(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.attachments(workspaceId,itemId);}
 @PostMapping("/attachments") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> addAttachment(@PathVariable Long workspaceId,@PathVariable Long itemId,@Valid @RequestBody AttachmentRequest r){return service.addAttachment(workspaceId,itemId,r);}
 @DeleteMapping("/attachments/{attachmentId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void deleteAttachment(@PathVariable Long workspaceId,@PathVariable Long itemId,@PathVariable Long attachmentId){service.deleteAttachment(workspaceId,itemId,attachmentId);}

 @PostMapping("/versions/snapshots") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> snapshot(@PathVariable Long workspaceId,@PathVariable Long itemId,@RequestBody(required=false) VersionSnapshotRequest r){return service.snapshot(workspaceId,itemId,r);}
 @GetMapping("/versions") public List<Map<String,Object>> versions(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.versions(workspaceId,itemId);}
 @GetMapping("/versions/{versionId}") public Map<String,Object> version(@PathVariable Long workspaceId,@PathVariable Long itemId,@PathVariable Long versionId){return service.version(workspaceId,itemId,versionId);}
}
