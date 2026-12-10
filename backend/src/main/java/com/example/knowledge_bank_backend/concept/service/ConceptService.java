package com.example.knowledge_bank_backend.concept.service;
import com.example.knowledge_bank_backend.concept.dto.*;
import com.example.knowledge_bank_backend.concept.repository.ConceptRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class ConceptService {
 private static final Set<String> TYPES=Set.of("RELATED_TO","PART_OF","PREREQUISITE_OF","CONTRASTS_WITH","CAUSES","EXAMPLE_OF");
 private final ConceptRepository repo;
 public ConceptService(ConceptRepository repo){this.repo=repo;}
 public List<Map<String,Object>> list(Long w){return repo.list(w);}
 @Transactional public Map<String,Object> create(Long w,ConceptRequest r){
  Long id=repo.create(w,r.name().trim(),r.definition(),r.description());
  return repo.list(w).stream().filter(x->id.equals(((Number)x.get("conceptId")).longValue())).findFirst().orElseThrow();
 }
 @Transactional public void archive(Long w,Long id){if(repo.archive(w,id)==0)throw new IllegalArgumentException("Concept not found.");}
 public List<Map<String,Object>> itemConcepts(Long w,Long item){checkItem(w,item);return repo.itemConcepts(w,item);}
 @Transactional public List<Map<String,Object>> replaceItemConcepts(Long w,Long item,ConceptLinkRequest r){
  checkItem(w,item);if(r.conceptIds().stream().anyMatch(Objects::isNull))throw new IllegalArgumentException("Concept IDs cannot contain null.");
  List<Long> ids=r.conceptIds().stream().distinct().toList();
  for(Long id:ids)if(!repo.exists(w,id))throw new IllegalArgumentException("Concept "+id+" is not active in this workspace.");
  repo.clearItemConcepts(item);ids.forEach(id->repo.linkItemConcept(item,id));return repo.itemConcepts(w,item);
 }
 @Transactional public Map<String,Object> addRelationship(Long w,ConceptRelationshipRequest r){
  String type=r.relationshipType().trim().toUpperCase();
  if(!TYPES.contains(type))throw new IllegalArgumentException("Unsupported relationshipType: "+type);
  if(r.fromConceptId().equals(r.toConceptId()))throw new IllegalArgumentException("A concept cannot relate to itself.");
  if(!repo.exists(w,r.fromConceptId())||!repo.exists(w,r.toConceptId()))throw new IllegalArgumentException("Both concepts must be active in this workspace.");
  Long id=repo.relationship(w,r.fromConceptId(),r.toConceptId(),type,r.description());
  return repo.relationships(w,r.fromConceptId()).stream().filter(x->id.equals(((Number)x.get("relationshipId")).longValue())).findFirst().orElseThrow();
 }
 public List<Map<String,Object>> relationships(Long w,Long concept){if(!repo.exists(w,concept))throw new IllegalArgumentException("Concept not found.");return repo.relationships(w,concept);}
 @Transactional public void deleteRelationship(Long w,Long id){if(repo.deleteRelationship(w,id)==0)throw new IllegalArgumentException("Relationship not found.");}
 private void checkItem(Long w,Long item){if(!repo.itemExists(w,item))throw new IllegalArgumentException("Knowledge item not found in this workspace.");}
}
