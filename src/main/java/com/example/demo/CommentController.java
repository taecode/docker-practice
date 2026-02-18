package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final NotificationRepository notificationRepository;
    private final SseService sseService;

    public CommentController(CommentRepository commentRepository,
                             PostRepository postRepository,
                             NotificationRepository notificationRepository,
                             SseService sseService) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.notificationRepository = notificationRepository;
        this.sseService = sseService;
    }

    @GetMapping
    public List<Comment> getComments(@PathVariable Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Comment createComment(@PathVariable Long postId,
                                 @RequestBody Comment comment,
                                 @AuthenticationPrincipal AuthPrincipal principal) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        comment.setPostId(postId);
        comment.setUserId(principal.getId());
        comment.setAuthor(principal.getUsername());
        Comment saved = commentRepository.save(comment);

        // 게시글 작성자가 본인이 아닐 때만 알림 전송
        if (post.getUserId() != null && !post.getUserId().equals(principal.getId())) {
            String msg = principal.getUsername() + "님이 '" + post.getTitle() + "' 게시글에 댓글을 남겼습니다.";
            Notification notification = new Notification();
            notification.setUserId(post.getUserId());
            notification.setPostId(postId);
            notification.setCommentId(saved.getId());
            notification.setMessage(msg);
            notificationRepository.save(notification);

            sseService.sendEvent(post.getUserId(), Map.of(
                    "message", msg,
                    "postId", postId,
                    "commentId", saved.getId()
            ));
        }

        return saved;
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long postId,
                              @PathVariable Long commentId,
                              @AuthenticationPrincipal AuthPrincipal principal) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!comment.getPostId().equals(postId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (!principal.getId().equals(comment.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 댓글만 삭제할 수 있습니다.");
        }
        commentRepository.deleteById(commentId);
    }
}
