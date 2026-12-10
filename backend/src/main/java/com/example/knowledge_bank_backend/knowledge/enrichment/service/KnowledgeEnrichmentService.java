package com.example.knowledge_bank_backend.knowledge.enrichment.service;
import com.example.knowledge_bank_backend.knowledge.enrichment.dto.*;
import com.example.knowledge_bank_backend.knowledge.enrichment.repository.KnowledgeEnrichmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class KnowledgeEnrichmentService {
 private static final Set<String> SOURCE_TYPES=Set.of("URL","BOOK","JOURNAL","VIDEO","PODCAST","DOCUMENT","OTHER");
 private final KnowledgeEnrichmentRepository repo;
 public KnowledgeEnrichmentService(KnowledgeEnrichmentRepository repo){this.repo=repo;}
 private void check(Long w,Long i){if(!repo.itemExists(w,i))throw new IllegalArgumentException("Knowledge item was not found in this workspace.");}
 public List<Map<String,Object>> sources(Long w,Long i){check(w,i);return repo.sources(i);}
 @Transactional public Map<String,Object> addSource(Long w,Long i,SourceRequest r){
  check(w,i);String t=r.sourceType().trim().toUpperCase();if(!SOURCE_TYPES.contains(t))throw new IllegalArgumentException("Unsupported sourceType: "+t);
  Long id=repo.addSource(i,r);return repo.sources(i).stream().filter(x->id.equals(((Number)x.get("sourceId")).longValue())).findFirst().orElseThrow();
 }
 @Transactional public void deleteSource(Long w,Long i,Long id){check(w,i);if(repo.deleteSource(i,id)==0)throw new IllegalArgumentException("Source not found.");}
 public List<Map<String,Object>> attachments(Long w,Long i){check(w,i);return repo.attachments(i);}
 @Transactional public Map<String,Object> addAttachment(Long w,Long i,AttachmentRequest r){
  check(w,i);Long id=repo.addAttachment(i,r);return repo.attachments(i).stream().filter(x->id.equals(((Number)x.get("attachmentId")).longValue())).findFirst().orElseThrow();
 }
 @Transactional public void deleteAttachment(Long w,Long i,Long id){check(w,i);if(repo.deleteAttachment(i,id)==0)throw new IllegalArgumentException("Attachment not found.");}
 @Transactional public Map<String,Object> snapshot(Long w,Long i,VersionSnapshotRequest r){check(w,i);Long id=repo.createSnapshot(i,r);return repo.version(i,id);}
 public List<Map<String,Object>> versions(Long w,Long i){check(w,i);return repo.versions(i);}
 public Map<String,Object> version(Long w,Long i,Long id){check(w,i);return repo.version(i,id);}
}
