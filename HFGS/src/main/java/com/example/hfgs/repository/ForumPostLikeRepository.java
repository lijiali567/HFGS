package com.example.hfgs.repository;

import com.example.hfgs.entity.ForumPostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ForumPostLikeRepository extends JpaRepository<ForumPostLike, Integer> {

    Optional<ForumPostLike> findByUserIdAndPostId(Integer userId, Integer postId);

    boolean existsByUserIdAndPostId(Integer userId, Integer postId);

    List<ForumPostLike> findByUserIdAndPostIdIn(Integer userId, Collection<Integer> postIds);

    void deleteByPostId(Integer postId);
}
