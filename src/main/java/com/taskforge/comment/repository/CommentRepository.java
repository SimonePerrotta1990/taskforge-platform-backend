package com.taskforge.comment.repository;

import com.taskforge.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Returns comments for a specific task ordered by newest first.
     */
    List<Comment> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}