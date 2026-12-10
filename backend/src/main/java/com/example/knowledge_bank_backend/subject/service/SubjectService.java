package com.example.knowledge_bank_backend.subject.service;

import com.example.knowledge_bank_backend.subject.dto.SubjectRequest;
import com.example.knowledge_bank_backend.subject.dto.SubjectResponse;
import com.example.knowledge_bank_backend.subject.entity.Subject;
import com.example.knowledge_bank_backend.subject.repository.SubjectRepository;
import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import com.example.knowledge_bank_backend.workspace.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final WorkspaceRepository workspaceRepository;

    public SubjectService(SubjectRepository subjectRepository,
                          WorkspaceRepository workspaceRepository) {
        this.subjectRepository = subjectRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @Transactional
    public SubjectResponse create(Long workspaceId, SubjectRequest request) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new NoSuchElementException("Workspace not found"));

        String name = request.name().trim();
        if (subjectRepository.existsByWorkspace_WorkspaceIdAndNameIgnoreCaseAndArchivedFalse(workspaceId, name)) {
            throw new IllegalArgumentException("A subject with this name already exists in the workspace");
        }

        int order = request.displayOrder() == null ? 0 : request.displayOrder();
        validateOrder(order);

        Subject subject = new Subject(workspace, name, request.description(),
                request.color(), request.icon(), order);
        return toResponse(subjectRepository.save(subject));
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> list(Long workspaceId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NoSuchElementException("Workspace not found");
        }
        return subjectRepository
                .findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(workspaceId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public SubjectResponse update(Long subjectId, SubjectRequest request) {
        Subject subject = getSubject(subjectId);
        String name = request.name().trim();

        boolean duplicate = subjectRepository
                .findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(
                        subject.getWorkspace().getWorkspaceId())
                .stream()
                .anyMatch(existing -> !existing.getSubjectId().equals(subjectId)
                        && existing.getName().equalsIgnoreCase(name));

        if (duplicate) throw new IllegalArgumentException("A subject with this name already exists in the workspace");

        int order = request.displayOrder() == null ? subject.getDisplayOrder() : request.displayOrder();
        validateOrder(order);
        subject.update(name, request.description(), request.color(), request.icon(), order);
        return toResponse(subject);
    }

    @Transactional
    public void archive(Long subjectId) {
        getSubject(subjectId).archive();
    }

    private Subject getSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Subject not found"));
    }

    private void validateOrder(int order) {
        if (order < 0) throw new IllegalArgumentException("Display order cannot be negative");
    }

    private SubjectResponse toResponse(Subject s) {
        return new SubjectResponse(s.getSubjectId(), s.getSubjectUuid(),
                s.getWorkspace().getWorkspaceId(), s.getName(), s.getDescription(),
                s.getColor(), s.getIcon(), s.getDisplayOrder(), s.isArchived());
    }
}
