package com.Vikas.RedisGuard.Controller;

import com.Vikas.RedisGuard.Dto.CreateCommentRequest;
import com.Vikas.RedisGuard.Entity.Comment;
import com.Vikas.RedisGuard.Service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/{postId}/comments")
    public Comment addComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request){

        return commentService.addComment(
                postId,
                request
        );
    }
}