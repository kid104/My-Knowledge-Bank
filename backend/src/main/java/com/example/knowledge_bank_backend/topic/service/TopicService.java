package com.example.knowledge_bank_backend.topic.service;

import com.example.knowledge_bank_backend.subject.entity.Subject;
import com.example.knowledge_bank_backend.subject.repository.SubjectRepository;
import com.example.knowledge_bank_backend.topic.dto.TopicRequest;
import com.example.knowledge_bank_backend.topic.dto.TopicResponse;
import com.example.knowledge_bank_backend.topic.entity.Topic;
import com.example.knowledge_bank_backend.topic.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TopicService {

    private final TopicRepository topicRepository;
    private final SubjectRepository subjectRepository;

    public TopicService(TopicRepository topicRepository,
                        SubjectRepository subjectRepository) {
        this.topicRepository = topicRepository;
        this.subjectRepository = subjectRepository;
    }

    @Transactional
    public TopicResponse create(Long subjectId, TopicRequest request) {
        Subject subject = getSubject(subjectId);
        Topic parent = resolveParent(subject, request.parentTopicId());
        String name = request.name().trim();

        ensureSiblingNameAvailable(subjectId, parent, name, null);
        int order = request.displayOrder() == null ? 0 : request.displayOrder();
        validateOrder(order);

        Topic topic = new Topic(subject, parent, name, request.description(), order);
        return toResponse(topicRepository.save(topic));
    }

    @Transactional(readOnly = true)
    public List<TopicResponse> list(Long subjectId) {
        getSubject(subjectId);
        return topicRepository
                .findAllBySubject_SubjectIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(subjectId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TopicResponse update(Long topicId, TopicRequest request) {
        Topic topic = getTopic(topicId);
        Topic parent = resolveParent(topic.getSubject(), request.parentTopicId());

        if (parent != null && parent.getTopicId().equals(topicId)) {
            throw new IllegalArgumentException("A topic cannot be its own parent");
        }
        ensureNotDescendant(topic, parent);

        String name = request.name().trim();
        ensureSiblingNameAvailable(topic.getSubject().getSubjectId(), parent, name, topicId);
        int order = request.displayOrder() == null ? topic.getDisplayOrder() : request.displayOrder();
        validateOrder(order);

        topic.update(parent, name, request.description(), order);
        return toResponse(topic);
    }

    @Transactional
    public void archive(Long topicId) {
        getTopic(topicId).archive();
    }

    private Subject getSubject(Long id) {
        return subjectRepository.findById(id)
                .filter(s -> !s.isArchived())
                .orElseThrow(() -> new NoSuchElementException("Subject not found or archived"));
    }

    private Topic getTopic(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Topic not found"));
    }

    private Topic resolveParent(Subject subject, Long parentId) {
        if (parentId == null) return null;
        Topic parent = getTopic(parentId);
        if (parent.isArchived()) throw new IllegalArgumentException("Cannot use an archived parent topic");
        if (!parent.getSubject().getSubjectId().equals(subject.getSubjectId())) {
            throw new IllegalArgumentException("Parent topic must belong to the same subject");
        }
        return parent;
    }

    private void ensureSiblingNameAvailable(Long subjectId, Topic parent,
                                            String name, Long excludedTopicId) {
        List<Topic> siblings = topicRepository
                .findAllBySubject_SubjectIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(subjectId);

        boolean duplicate = siblings.stream().anyMatch(existing -> {
            if (excludedTopicId != null && existing.getTopicId().equals(excludedTopicId)) return false;
            Long existingParentId = existing.getParentTopic() == null
                    ? null : existing.getParentTopic().getTopicId();
            Long requestedParentId = parent == null ? null : parent.getTopicId();
            return java.util.Objects.equals(existingParentId, requestedParentId)
                    && existing.getName().equalsIgnoreCase(name);
        });

        if (duplicate) throw new IllegalArgumentException("A sibling topic with this name already exists");
    }

    private void ensureNotDescendant(Topic moving, Topic proposedParent) {
        Topic current = proposedParent;
        while (current != null) {
            if (current.getTopicId().equals(moving.getTopicId())) {
                throw new IllegalArgumentException("Moving this topic would create a circular hierarchy");
            }
            current = current.getParentTopic();
        }
    }

    private void validateOrder(int order) {
        if (order < 0) throw new IllegalArgumentException("Display order cannot be negative");
    }

    private TopicResponse toResponse(Topic t) {
        return new TopicResponse(t.getTopicId(), t.getTopicUuid(),
                t.getSubject().getSubjectId(),
                t.getParentTopic() == null ? null : t.getParentTopic().getTopicId(),
                t.getName(), t.getDescription(), t.getDisplayOrder(), t.isArchived());
    }
}
