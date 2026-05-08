package com.Vikas.Assesment.Service;

import com.Vikas.Assesment.Dto.CreatePostRequest;
import com.Vikas.Assesment.Entity.Post;
import com.Vikas.Assesment.Repository.PostRepository;
import com.Vikas.Assesment.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final ViralityService viralityService;
    private final UserRepository userRepository;


    public Post createPost(CreatePostRequest request){
        userRepository.findById((long) request.getAuthorId()).orElseThrow(()->new RuntimeException("User not found"));
        Post post= Post.builder().authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .build();
        return postRepository.save(post);
    }
    public String likePost(Long postId){

        Post post=postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post Not Found"));
        viralityService.increaseVirality(postId, 20);

        return "Post liked successfully";
    }
}
