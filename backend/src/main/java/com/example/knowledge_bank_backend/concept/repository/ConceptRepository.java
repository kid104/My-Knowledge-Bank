package com.example.knowledge_bank_backend.concept.repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class ConceptRepository {
 private final JdbcTemplate jdbc;
 public ConceptRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public List<Map<String,Object>> list(Long w){return jdbc.queryForList("SELECT concept_id AS conceptId,concept_uuid AS conceptUuid,workspace_id AS workspaceId,name,definition,description,created_at AS createdAt,updated_at AS updatedAt FROM concepts WHERE workspace_id=? AND is_archived=FALSE ORDER BY name",w);}
 public Long create(Long w,String name,String definition,String description){
  jdbc.update("INSERT INTO concepts(concept_uuid,workspace_id,name,definition,description) VALUES(?,?,?,?,?)",java.util.UUID.randomUUID().toString(),w,name,definition,description);
  return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
 }
 public boolean exists(Long w,Long id){Integer n=jdbc.queryForObject("SELECT COUNT(*) FROM concepts WHERE workspace_id=? AND concept_id=? AND is_archived=FALSE",Integer.class,w,id);return n!=null&&n>0;}
 public int archive(Long w,Long id){return jdbc.update("UPDATE concepts SET is_archived=TRUE WHERE workspace_id=? AND concept_id=? AND is_archived=FALSE",w,id);}
 public List<Map<String,Object>> itemConcepts(Long w,Long item){
  return jdbc.queryForList("SELECT c.concept_id AS conceptId,c.name,c.definition,c.description FROM knowledge_concepts kc JOIN concepts c ON c.concept_id=kc.concept_id JOIN knowledge_items ki ON ki.item_id=kc.item_id WHERE ki.workspace_id=? AND ki.item_id=? AND ki.is_archived=FALSE AND c.is_archived=FALSE ORDER BY c.name",w,item);
 }
 public void clearItemConcepts(Long item){jdbc.update("DELETE FROM knowledge_concepts WHERE item_id=?",item);}
 public void linkItemConcept(Long item,Long concept){jdbc.update("INSERT INTO knowledge_concepts(item_id,concept_id) VALUES(?,?)",item,concept);}
 public boolean itemExists(Long w,Long item){Integer n=jdbc.queryForObject("SELECT COUNT(*) FROM knowledge_items WHERE workspace_id=? AND item_id=? AND is_archived=FALSE",Integer.class,w,item);return n!=null&&n>0;}
 public Long relationship(Long w,Long from,Long to,String type,String desc){
  jdbc.update("INSERT INTO concept_relationships(workspace_id,from_concept_id,to_concept_id,relationship_type,description) VALUES(?,?,?,?,?)",w,from,to,type,desc);
  return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
 }
 public List<Map<String,Object>> relationships(Long w,Long concept){
  return jdbc.queryForList("SELECT relationship_id AS relationshipId,from_concept_id AS fromConceptId,to_concept_id AS toConceptId,relationship_type AS relationshipType,description FROM concept_relationships WHERE workspace_id=? AND (from_concept_id=? OR to_concept_id=?) ORDER BY relationship_id DESC",w,concept,concept);
 }
 public int deleteRelationship(Long w,Long id){return jdbc.update("DELETE FROM concept_relationships WHERE workspace_id=? AND relationship_id=?",w,id);}
}
