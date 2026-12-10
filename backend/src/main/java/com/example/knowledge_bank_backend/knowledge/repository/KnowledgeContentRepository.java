package com.example.knowledge_bank_backend.knowledge.repository;
import com.example.knowledge_bank_backend.knowledge.entity.KnowledgeContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface KnowledgeContentRepository extends JpaRepository<KnowledgeContent,Long> {
 Optional<KnowledgeContent> findByItemId(Long itemId);
}
