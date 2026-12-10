package com.example.knowledge_bank_backend.tag.service;

import com.example.knowledge_bank_backend.tag.dto.TagRequest;
import com.example.knowledge_bank_backend.tag.dto.TagResponse;
import com.example.knowledge_bank_backend.tag.entity.Tag;
import com.example.knowledge_bank_backend.tag.repository.TagRepository;
import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import com.example.knowledge_bank_backend.workspace.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final WorkspaceRepository workspaceRepository;

    public TagService(TagRepository tagRepository,
                      WorkspaceRepository workspaceRepository) {
        this.tagRepository = tagRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @Transactional
    public TagResponse create(Long workspaceId, TagRequest request) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new NoSuchElementException("Workspace not found"));
        String name = request.name().trim();

        if (tagRepository.existsByWorkspace_WorkspaceIdAndNameIgnoreCaseAndArchivedFalse(workspaceId, name)) {
            throw new IllegalArgumentException("A tag with this name already exists in the workspace");
        }

        return toResponse(tagRepository.save(new Tag(workspace, name, request.color())));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> list(Long workspaceId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NoSuchElementException("Workspace not found");
        }
        return tagRepository.findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByNameAsc(workspaceId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TagResponse update(Long tagId, TagRequest request) {
        Tag tag = getTag(tagId);
        String name = request.name().trim();

        boolean duplicate = tagRepository
                .findAllByWorkspace_WorkspaceIdAndArchivedFalseOrderByNameAsc(
                        tag.getWorkspace().getWorkspaceId())
                .stream()
                .anyMatch(existing -> !existing.getTagId().equals(tagId)
                        && existing.getName().equalsIgnoreCase(name));

        if (duplicate) throw new IllegalArgumentException("A tag with this name already exists in the workspace");
        tag.update(name, request.color());
        return toResponse(tag);
    }

    @Transactional
    public void archive(Long tagId) {
        getTag(tagId).archive();
    }

    private Tag getTag(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
    }

    private TagResponse toResponse(Tag t) {
        return new TagResponse(t.getTagId(), t.getTagUuid(),
                t.getWorkspace().getWorkspaceId(), t.getName(),
                t.getColor(), t.isArchived());
    }
}
