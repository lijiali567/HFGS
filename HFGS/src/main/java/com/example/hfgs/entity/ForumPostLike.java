package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "forum_post_like", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}))
@Data
public class ForumPostLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "post_id", nullable = false)
    private Integer postId;
}
