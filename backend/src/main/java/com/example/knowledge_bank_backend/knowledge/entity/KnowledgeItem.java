package com.example.knowledge_bank_backend.knowledge.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="knowledge_items")
public class KnowledgeItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="item_id") private Long itemId;
 @Column(name="item_uuid",nullable=false,length=36,unique=true) private String itemUuid;
 @Column(name="workspace_id",nullable=false) private Long workspaceId;
 @Column(name="created_by_user_id",nullable=false) private Long createdByUserId;
 @Column(nullable=false,length=255) private String title;
 @Column(columnDefinition="TEXT") private String summary;
 @Column(name="item_type",nullable=false,length=30) private String itemType="NOTE";
 @Column(name="item_status",nullable=false,length=20) private String itemStatus="ACTIVE";
 @Column(name="source_url",length=2048) private String sourceUrl;
 @Column(name="cover_image_path",length=1024) private String coverImagePath;
 @Column(name="is_favorite",nullable=false) private boolean favorite;
 @Column(name="is_archived",nullable=false) private boolean archived;
 @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",insertable=false,updatable=false) private LocalDateTime updatedAt;
 public Long getItemId(){return itemId;} public String getItemUuid(){return itemUuid;}
 public Long getWorkspaceId(){return workspaceId;} public void setWorkspaceId(Long v){workspaceId=v;}
 public Long getCreatedByUserId(){return createdByUserId;} public void setCreatedByUserId(Long v){createdByUserId=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
 public String getItemType(){return itemType;} public void setItemType(String v){itemType=v;}
 public String getItemStatus(){return itemStatus;} public void setItemStatus(String v){itemStatus=v;}
 public String getSourceUrl(){return sourceUrl;} public void setSourceUrl(String v){sourceUrl=v;}
 public String getCoverImagePath(){return coverImagePath;} public void setCoverImagePath(String v){coverImagePath=v;}
 public boolean isFavorite(){return favorite;} public void setFavorite(boolean v){favorite=v;}
 public boolean isArchived(){return archived;} public void setArchived(boolean v){archived=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
 public void setItemUuid(String v){itemUuid=v;}
}
