package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.ForumComment;
import com.example.hfgs.entity.ForumPost;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.ForumService;
import com.example.hfgs.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/forum")
@RequiredArgsConstructor
public class ForumController {

    private final ForumService forumService;
    private final UserService userService;

    @GetMapping("/posts")
    public ApiResponse<Map<String, Object>> listPosts(@RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size,
                                                       @AuthenticationPrincipal UserDetails userDetails) {
        Page<ForumPost> p = forumService.listPosts(page, size);
        List<Integer> uids = p.getContent().stream().map(ForumPost::getUserId).collect(Collectors.toList());
        Map<String, Object> m = new HashMap<>();
        m.put("content", p.getContent());
        m.put("totalElements", p.getTotalElements());
        m.put("userNames", forumService.userNames(uids));
        if (userDetails != null) {
            User u = userService.getByUsername(userDetails.getUsername());
            List<Integer> postIds = p.getContent().stream().map(ForumPost::getId).collect(Collectors.toList());
            m.put("likedPostIds", forumService.getLikedPostIds(u.getId(), postIds));
        } else {
            m.put("likedPostIds", java.util.Collections.emptySet());
        }
        return ApiResponse.success(m);
    }

    @GetMapping("/posts/{id}")
    public ApiResponse<Map<String, Object>> getPost(@PathVariable Integer id,
                                                      @AuthenticationPrincipal UserDetails userDetails) {
        ForumPost post = forumService.getPost(id);
        List<ForumComment> comments = forumService.listComments(id);
        List<Integer> uids = new ArrayList<>();
        uids.add(post.getUserId());
        comments.forEach(c -> uids.add(c.getUserId()));
        Map<String, Object> m = new HashMap<>();
        m.put("post", post);
        m.put("comments", comments);
        m.put("userNames", forumService.userNames(uids));
        if (userDetails != null) {
            int uid = userService.getByUsername(userDetails.getUsername()).getId();
            m.put("liked", forumService.isLiked(uid, id));
        } else {
            m.put("liked", false);
        }
        return ApiResponse.success(m);
    }

    @PostMapping("/posts/{id}/like")
    public ApiResponse<Map<String, Object>> toggleLike(@AuthenticationPrincipal UserDetails userDetails,
                                                       @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        boolean liked = forumService.toggleLike(u.getId(), id);
        ForumPost post = forumService.getPost(id);
        Map<String, Object> m = new HashMap<>();
        m.put("liked", liked);
        m.put("likeCount", post.getLikeCount() != null ? post.getLikeCount() : 0);
        return ApiResponse.success(m);
    }

    @PostMapping("/posts")
    public ApiResponse<ForumPost> createPost(@AuthenticationPrincipal UserDetails userDetails,
                                             @RequestBody PostReq req) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(forumService.createPost(u.getId(), req.getTitle(), req.getContent(),
            req.getPostType(), req.getCoverImageUrl()));
    }

    @DeleteMapping("/posts/{id}")
    public ApiResponse<Void> deletePost(@AuthenticationPrincipal UserDetails userDetails,
                                        @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        forumService.deletePost(u.getId(), id);
        return ApiResponse.success(null);
    }

    @PostMapping("/posts/{id}/comments")
    public ApiResponse<ForumComment> addComment(@AuthenticationPrincipal UserDetails userDetails,
                                                @PathVariable Integer id,
                                                @RequestBody CommentReq req) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(forumService.addComment(u.getId(), id, req.getContent(), req.getParentId()));
    }

    @DeleteMapping("/comments/{id}")
    public ApiResponse<Void> deleteComment(@AuthenticationPrincipal UserDetails userDetails,
                                           @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        forumService.deleteComment(u.getId(), id);
        return ApiResponse.success(null);
    }

    @PostMapping("/upload-cover")
    public ApiResponse<String> uploadCover(@RequestParam("file") MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) throw new RuntimeException("请选择图片");
        Path dir = Paths.get("uploads", "forum").toAbsolutePath().normalize();
        Files.createDirectories(dir);
        String orig = file.getOriginalFilename();
        String ext = orig != null && orig.contains(".") ? orig.substring(orig.lastIndexOf(".")).toLowerCase() : ".jpg";
        String filename = UUID.randomUUID() + ext;
        file.transferTo(dir.resolve(filename));
        return ApiResponse.success("/uploads/forum/" + filename);
    }

    @Data
    public static class PostReq {
        private String title;
        private String content;
        private String postType;
        private String coverImageUrl;
    }

    @Data
    public static class CommentReq {
        private String content;
        private Integer parentId;
    }
}
