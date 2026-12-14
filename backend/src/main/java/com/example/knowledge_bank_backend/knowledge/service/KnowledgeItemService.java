package com.example.knowledge_bank_backend.knowledge.service;
import com.example.knowledge_bank_backend.knowledge.dto.*;
import com.example.knowledge_bank_backend.knowledge.entity.*;
import com.example.knowledge_bank_backend.knowledge.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
@Service
public class KnowledgeItemService {
 private static final Set<String> TYPES=Set.of("NOTE","ARTICLE","BOOKMARK","QUOTE","RESOURCE","IDEA","VIDEO","LINK","FILE");
 private static final Set<String> STATUSES=Set.of("ACTIVE","DRAFT");
 private static final Set<String> FORMATS=Set.of("MARKDOWN","PLAIN_TEXT","HTML","JSON");
 private final KnowledgeItemRepository items; private final KnowledgeContentRepository contents; private final JdbcTemplate jdbc;
 public KnowledgeItemService(KnowledgeItemRepository i,KnowledgeContentRepository c,JdbcTemplate jdbc){items=i;contents=c;this.jdbc=jdbc;}
 @Transactional public KnowledgeItemResponse create(KnowledgeItemRequest r){
  validate(r); KnowledgeItem item=new KnowledgeItem(); item.setItemUuid(UUID.randomUUID().toString());
  apply(item,r); item.setArchived(false); item=items.save(item);
  KnowledgeContent c=new KnowledgeContent(); c.setItemId(item.getItemId()); applyContent(c,r); c=contents.save(c);
  jdbc.update("INSERT INTO daily_activity(workspace_id,user_id,activity_date,items_created) VALUES(?,?,CURDATE(),1) ON DUPLICATE KEY UPDATE items_created=items_created+1",
      item.getWorkspaceId(), item.getCreatedByUserId());
  return response(item,c);
 }
 public List<KnowledgeItemResponse> list(Long workspaceId,String query){
  List<KnowledgeItem> found=(query==null||query.isBlank())
   ?items.findAllByWorkspaceIdAndArchivedFalseOrderByUpdatedAtDesc(workspaceId)
   :items.findAllByWorkspaceIdAndArchivedFalseAndTitleContainingIgnoreCaseOrderByUpdatedAtDesc(workspaceId,query.trim());
  return found.stream().map(i->response(i,contents.findByItemId(i.getItemId()).orElse(null))).toList();
 }
 public KnowledgeItemResponse get(Long workspaceId,Long itemId){KnowledgeItem i=find(workspaceId,itemId);return response(i,contents.findByItemId(itemId).orElse(null));}
 @Transactional public KnowledgeItemResponse update(Long workspaceId,Long itemId,KnowledgeItemRequest r){
  if(!workspaceId.equals(r.workspaceId())) throw new IllegalArgumentException("Request workspaceId must match URL workspaceId.");
  validate(r); KnowledgeItem i=find(workspaceId,itemId); apply(i,r); i=items.save(i);
  KnowledgeContent c=contents.findByItemId(itemId).orElseGet(KnowledgeContent::new); c.setItemId(itemId); applyContent(c,r); c=contents.save(c);
  return response(i,c);
 }
 @Transactional public void archive(Long workspaceId,Long itemId){KnowledgeItem i=find(workspaceId,itemId);i.setArchived(true);items.save(i);}
 private KnowledgeItem find(Long w,Long id){return items.findByItemIdAndWorkspaceIdAndArchivedFalse(id,w).orElseThrow(()->new IllegalArgumentException("Knowledge item was not found in this workspace."));}
 private void apply(KnowledgeItem i,KnowledgeItemRequest r){
  i.setWorkspaceId(r.workspaceId());i.setCreatedByUserId(r.createdByUserId());i.setTitle(r.title().trim());i.setSummary(r.summary());
  i.setItemType(norm(r.itemType(),"NOTE"));i.setItemStatus(norm(r.itemStatus(),"ACTIVE"));i.setSourceUrl(r.sourceUrl());
  i.setCoverImagePath(r.coverImagePath());i.setFavorite(Boolean.TRUE.equals(r.favorite()));
 }
 private void applyContent(KnowledgeContent c,KnowledgeItemRequest r){c.setContentFormat(norm(r.contentFormat(),"MARKDOWN"));c.setContentText(r.contentText());c.setContentJson(r.contentJson());}
 private void validate(KnowledgeItemRequest r){
  String t=norm(r.itemType(),"NOTE"),s=norm(r.itemStatus(),"ACTIVE"),f=norm(r.contentFormat(),"MARKDOWN");
  if(!TYPES.contains(t))throw new IllegalArgumentException("Unsupported itemType: "+t);
  if(!STATUSES.contains(s))throw new IllegalArgumentException("Unsupported itemStatus: "+s);
  if(!FORMATS.contains(f))throw new IllegalArgumentException("Unsupported contentFormat: "+f);
  if("JSON".equals(f)&&r.contentJson()==null)throw new IllegalArgumentException("contentJson is required for JSON content.");
 }
 private String norm(String v,String d){return v==null||v.isBlank()?d:v.trim().toUpperCase();}
 private KnowledgeItemResponse response(KnowledgeItem i,KnowledgeContent c){
  return new KnowledgeItemResponse(i.getItemId(),i.getItemUuid(),i.getWorkspaceId(),i.getCreatedByUserId(),i.getTitle(),i.getSummary(),
   i.getItemType(),i.getItemStatus(),i.getSourceUrl(),i.getCoverImagePath(),i.isFavorite(),
   c==null?null:c.getContentFormat(),c==null?null:c.getContentText(),c==null?null:c.getContentJson(),i.getCreatedAt(),i.getUpdatedAt());
 }
}
