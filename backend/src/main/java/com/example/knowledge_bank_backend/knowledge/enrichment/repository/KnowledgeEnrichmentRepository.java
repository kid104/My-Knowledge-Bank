package com.example.knowledge_bank_backend.knowledge.enrichment.repository;
import com.example.knowledge_bank_backend.knowledge.enrichment.dto.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class KnowledgeEnrichmentRepository {
 private final JdbcTemplate jdbc;
 public KnowledgeEnrichmentRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}

 public boolean itemExists(Long workspaceId,Long itemId){
  Integer n=jdbc.queryForObject("SELECT COUNT(*) FROM knowledge_items WHERE item_id=? AND workspace_id=? AND is_archived=FALSE",Integer.class,itemId,workspaceId);
  return n!=null&&n>0;
 }
 public List<Map<String,Object>> sources(Long itemId){
  return jdbc.queryForList("SELECT source_id AS sourceId,item_id AS itemId,source_type AS sourceType,title,url,author,publisher,published_at AS publishedAt,accessed_at AS accessedAt,citation_text AS citationText,notes,created_at AS createdAt FROM knowledge_sources WHERE item_id=? ORDER BY created_at DESC",itemId);
 }
 public Long addSource(Long itemId,SourceRequest r){
  jdbc.update("INSERT INTO knowledge_sources(item_id,source_type,title,url,author,publisher,published_at,accessed_at,citation_text,notes) VALUES(?,?,?,?,?,?,?,?,?,?)",
   itemId,r.sourceType().trim().toUpperCase(),r.title().trim(),r.url(),r.author(),r.publisher(),r.publishedAt(),Timestamp.from(java.time.Instant.now()),r.citationText(),r.notes());
  return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
 }
 public int deleteSource(Long itemId,Long sourceId){return jdbc.update("DELETE FROM knowledge_sources WHERE item_id=? AND source_id=?",itemId,sourceId);}
 public List<Map<String,Object>> attachments(Long itemId){
  return jdbc.queryForList("SELECT attachment_id AS attachmentId,item_id AS itemId,original_file_name AS originalFileName,stored_file_name AS storedFileName,mime_type AS mimeType,file_size_bytes AS fileSizeBytes,storage_path AS storagePath,checksum_sha256 AS checksumSha256,created_at AS createdAt FROM knowledge_attachments WHERE item_id=? ORDER BY created_at DESC",itemId);
 }
 public Long addAttachment(Long itemId,AttachmentRequest r){
  jdbc.update("INSERT INTO knowledge_attachments(item_id,original_file_name,stored_file_name,mime_type,file_size_bytes,storage_path,checksum_sha256) VALUES(?,?,?,?,?,?,?)",
   itemId,r.originalFileName(),r.storedFileName(),r.mimeType(),r.fileSizeBytes(),r.storagePath(),r.checksumSha256());
  return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
 }
 public int deleteAttachment(Long itemId,Long id){return jdbc.update("DELETE FROM knowledge_attachments WHERE item_id=? AND attachment_id=?",itemId,id);}
 public Long createSnapshot(Long itemId,VersionSnapshotRequest r){
  Map<String,Object> item=jdbc.queryForMap("SELECT title,summary,item_type,item_status FROM knowledge_items WHERE item_id=?",itemId);
  Map<String,Object> content=jdbc.query("SELECT content_format,content_text,content_json FROM knowledge_contents WHERE item_id=?",
   rs->{if(!rs.next())return Collections.<String,Object>emptyMap();Map<String,Object> m=new HashMap<>();m.put("contentFormat",rs.getString(1));m.put("contentText",rs.getString(2));m.put("contentJson",rs.getString(3));return m;},itemId);
  Integer max=jdbc.queryForObject("SELECT COALESCE(MAX(version_number),0) FROM knowledge_item_versions WHERE item_id=?",Integer.class,itemId);
  int next=(max==null?0:max)+1;
  jdbc.update("INSERT INTO knowledge_item_versions(item_id,version_number,title,summary,item_type,item_status,content_format,content_text,content_json,changed_by_user_id,change_note) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
   itemId,next,item.get("title"),item.get("summary"),item.get("item_type"),item.get("item_status"),
   content.get("contentFormat"),content.get("contentText"),content.get("contentJson"),
   r==null?null:r.changedByUserId(),r==null?null:r.changeNote());
  return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
 }
 public List<Map<String,Object>> versions(Long itemId){
  return jdbc.queryForList("SELECT version_id AS versionId,item_id AS itemId,version_number AS versionNumber,title,summary,item_type AS itemType,item_status AS itemStatus,content_format AS contentFormat,changed_by_user_id AS changedByUserId,change_note AS changeNote,created_at AS createdAt FROM knowledge_item_versions WHERE item_id=? ORDER BY version_number DESC",itemId);
 }
 public Map<String,Object> version(Long itemId,Long versionId){
  List<Map<String,Object>> rows=jdbc.queryForList("SELECT version_id AS versionId,item_id AS itemId,version_number AS versionNumber,title,summary,item_type AS itemType,item_status AS itemStatus,content_format AS contentFormat,content_text AS contentText,content_json AS contentJson,changed_by_user_id AS changedByUserId,change_note AS changeNote,created_at AS createdAt FROM knowledge_item_versions WHERE item_id=? AND version_id=?",itemId,versionId);
  if(rows.isEmpty())throw new IllegalArgumentException("Version was not found for this knowledge item.");
  return rows.get(0);
 }
}
