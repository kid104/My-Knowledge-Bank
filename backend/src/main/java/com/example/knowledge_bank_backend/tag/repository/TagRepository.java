package com.example.knowledge_bank_backend.tag.repository;

import com.example.knowledge_bank_backend.tag.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByNameAsc(Long workspaceId);
    boolean existsByWorkspace_WorkspaceIdAndNameIgnoreCaseAndArchivedFalse(Long workspaceId, String name);
}
