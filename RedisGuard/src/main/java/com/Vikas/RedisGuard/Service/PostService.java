package com.Vikas.RedisGuard.Service;

import com.Vikas.RedisGuard.Dto.CreatePostRequest;
import com.Vikas.RedisGuard.Entity.Comment;
import com.Vikas.RedisGuard.Entity.Post;
import com.Vikas.RedisGuard.Repository.BotRepository;
import com.Vikas.RedisGuard.Repository.CommentRepository;
import com.Vikas.RedisGuard.Repository.PostRepository;
import com.Vikas.RedisGuard.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final ViralityService viralityService;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final BotRepository botRepository;
    public Post createPost(CreatePostRequest request){
        if("HUMAN".equalsIgnoreCase(request.getAuthorType()))
        {
            userRepository.findById((long) request.getAuthorId()).orElseThrow(()->new RuntimeException("Human User not found"));
        }
       else if ("BOT".equalsIgnoreCase(request.getAuthorType())){
            botRepository.findById((long) request.getAuthorId()).orElseThrow(()->new RuntimeException("Bot not found"));
        }else {
            throw new RuntimeException("Invalid Author Type");
        }
        Post post= Post.builder().authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .build();
        return postRepository.save(post);
    }
    public String likePost(Long postId,Long userID){
        postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post Not Found"));
        userRepository.findById(userID).orElseThrow(()->new RuntimeException("User not found"));
        viralityService.increaseVirality(postId, 20);
        return "Post liked successfully";
    }
    public Integer calculateDepth(Long parentCommentId){
        if(parentCommentId == null)
        {
            return 1;
        }
        Comment parent = commentRepository.findById(parentCommentId).orElseThrow(() -> new RuntimeException("Parent comment not found"));
        return parent.getDepthLevel() + 1;
    }
}
