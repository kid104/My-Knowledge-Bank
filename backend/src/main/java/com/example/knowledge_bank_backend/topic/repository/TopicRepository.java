package com.example.knowledge_bank_backend.topic.repository;

import com.example.knowledge_bank_backend.topic.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findAllBySubject_SubjectIdAndArchivedFalseOrderByDisplayOrderAscNameAsc(Long subjectId);

    boolean existsBySubject_SubjectIdAndParentTopicIsNullAndNameIgnoreCaseAndArchivedFalse(
            Long subjectId, String name);

    boolean existsBySubject_SubjectIdAndParentTopic_TopicIdAndNameIgnoreCaseAndArchivedFalse(
            Long subjectId, Long parentTopicId, String name);
}
