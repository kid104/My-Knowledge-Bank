package com.example.knowledge_bank_backend.knowledge.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="knowledge_contents")
public class KnowledgeContent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="content_id") private Long contentId;
 @Column(name="item_id",nullable=false,unique=true) private Long itemId;
 @Column(name="content_format",nullable=false,length=20) private String contentFormat="MARKDOWN";
 @Lob @Column(name="content_text",columnDefinition="LONGTEXT") private String contentText;
 @Lob @Column(name="content_json",columnDefinition="LONGTEXT") private String contentJson;
 @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",insertable=false,updatable=false) private LocalDateTime updatedAt;
 public Long getContentId(){return contentId;} public Long getItemId(){return itemId;} public void setItemId(Long v){itemId=v;}
 public String getContentFormat(){return contentFormat;} public void setContentFormat(String v){contentFormat=v;}
 public String getContentText(){return contentText;} public void setContentText(String v){contentText=v;}
 public String getContentJson(){return contentJson;} public void setContentJson(String v){contentJson=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
