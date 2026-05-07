package com.taskforge.attachment.repository;

import com.taskforge.attachment.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository used to access attachment records from the database.
 */
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    /**
     * Finds all attachments linked to a specific task.
     *
     * @param taskId task identifier
     * @return list of attachments belonging to the task
     */
    List<Attachment> findByTask_Id(Long taskId);
}