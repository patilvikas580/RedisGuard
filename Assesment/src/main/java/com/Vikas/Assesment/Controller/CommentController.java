package com.Vikas.Assesment.Controller;

import com.Vikas.Assesment.Dto.CreateCommentRequest;
import com.Vikas.Assesment.Entity.Comment;
import com.Vikas.Assesment.Service.CommentService;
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