package com.example.hfgs.repository;

import com.example.hfgs.entity.ForumComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForumCommentRepository extends JpaRepository<ForumComment, Integer> {

    List<ForumComment> findByPostIdOrderByCreatedAtAsc(Integer postId);

    List<ForumComment> findByParentId(Integer parentId);

    void deleteByPostId(Integer postId);
}
