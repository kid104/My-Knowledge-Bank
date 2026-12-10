package com.example.knowledge_bank_backend.subject.repository;

import com.example.knowledge_bank_backend.subject.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(Long workspaceId);
    boolean existsByWorkspace_WorkspaceIdAndNameIgnoreCaseAndArchivedFalse(Long workspaceId, String name);
}
