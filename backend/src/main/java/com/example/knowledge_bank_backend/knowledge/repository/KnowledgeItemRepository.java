package com.example.knowledge_bank_backend.knowledge.repository;
import com.example.knowledge_bank_backend.knowledge.entity.KnowledgeItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface KnowledgeItemRepository extends JpaRepository<KnowledgeItem,Long> {
 List<KnowledgeItem> findAllByWorkspaceIdAndArchivedFalseOrderByUpdatedAtDesc(Long workspaceId);
 List<KnowledgeItem> findAllByWorkspaceIdAndArchivedFalseAndTitleContainingIgnoreCaseOrderByUpdatedAtDesc(Long workspaceId,String title);
 Optional<KnowledgeItem> findByItemIdAndWorkspaceIdAndArchivedFalse(Long itemId,Long workspaceId);
}
