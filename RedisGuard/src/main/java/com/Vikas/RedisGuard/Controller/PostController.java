package com.Vikas.RedisGuard.Controller;

import com.Vikas.RedisGuard.Dto.CreatePostRequest;
import com.Vikas.RedisGuard.Entity.Post;
import com.Vikas.RedisGuard.Service.PostService;
import com.Vikas.RedisGuard.Service.ViralityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    @Autowired
    PostService postService;
    @Autowired
    ViralityService viralityService;

    @PostMapping
    public Post createPost(@RequestBody CreatePostRequest request){
        return postService.createPost(request);
    }
    @PostMapping("/{postId}/like")
    public String likePost(@PathVariable Long postId,@RequestParam Long userID){

        return postService.likePost(postId,userID);
    }
    @GetMapping("/{postId}/virality")
    public String getVirality(@PathVariable Long postId){
        return viralityService.getViralityScore(postId);
    }
}
