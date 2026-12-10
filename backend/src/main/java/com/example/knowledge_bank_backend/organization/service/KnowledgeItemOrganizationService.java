package com.example.knowledge_bank_backend.organization.service;

import com.example.knowledge_bank_backend.organization.dto.*;
import com.example.knowledge_bank_backend.organization.repository.KnowledgeItemOrganizationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class KnowledgeItemOrganizationService {
    private final KnowledgeItemOrganizationRepository repository;

    public KnowledgeItemOrganizationService(KnowledgeItemOrganizationRepository repository) {
        this.repository = repository;
    }

    public List<AssignedTopicResponse> getTopics(Long workspaceId, Long itemId) {
        ensureItem(workspaceId, itemId);
        return repository.findTopics(itemId);
    }

    @Transactional
    public List<AssignedTopicResponse> replaceTopics(Long workspaceId, Long itemId, IdListRequest request) {
        ensureItem(workspaceId, itemId);
        List<Long> ids = normalizeIds(request);
        for (Long id : ids) {
            if (!repository.activeTopicBelongsToWorkspace(id, workspaceId)) {
                throw new IllegalArgumentException("Topic " + id + " does not belong to this workspace or is archived.");
            }
        }
        repository.removeTopics(itemId);
        ids.forEach(id -> repository.addTopic(itemId, id));
        return repository.findTopics(itemId);
    }

    public List<AssignedTagResponse> getTags(Long workspaceId, Long itemId) {
        ensureItem(workspaceId, itemId);
        return repository.findTags(itemId);
    }

    @Transactional
    public List<AssignedTagResponse> replaceTags(Long workspaceId, Long itemId, IdListRequest request) {
        ensureItem(workspaceId, itemId);
        List<Long> ids = normalizeIds(request);
        for (Long id : ids) {
            if (!repository.activeTagBelongsToWorkspace(id, workspaceId)) {
                throw new IllegalArgumentException("Tag " + id + " does not belong to this workspace or is archived.");
            }
        }
        repository.removeTags(itemId);
        ids.forEach(id -> repository.addTag(itemId, id));
        return repository.findTags(itemId);
    }

    private void ensureItem(Long workspaceId, Long itemId) {
        if (!repository.activeItemBelongsToWorkspace(itemId, workspaceId)) {
            throw new IllegalArgumentException("Knowledge item was not found in this workspace.");
        }
    }

    private List<Long> normalizeIds(IdListRequest request) {
        if (request == null || request.ids() == null) {
            throw new IllegalArgumentException("ids is required; use an empty array to remove all assignments.");
        }
        if (request.ids().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("IDs cannot contain null values.");
        }
        return request.ids().stream().distinct().toList();
    }
}
