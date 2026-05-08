package com.Vikas.Assesment.Service;

import com.Vikas.Assesment.Dto.CreateCommentRequest;
import com.Vikas.Assesment.Entity.Comment;
import com.Vikas.Assesment.Entity.Post;
import com.Vikas.Assesment.Repository.BotRepository;
import com.Vikas.Assesment.Repository.CommentRepository;
import com.Vikas.Assesment.Repository.PostRepository;
import com.Vikas.Assesment.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final RedisGuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final PostRepository postRepository;

    @Transactional
    public Comment addComment(Long postId, CreateCommentRequest request)
    {
        Post post=postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post Not Found"));
        if("HUMAN".equalsIgnoreCase(request.getAuthorType())){
            userRepository.findById(request.getAuthorId()).orElseThrow(()->new RuntimeException("User not found"));
        }
        if("BOT".equalsIgnoreCase(request.getAuthorType())){
            botRepository.findById(request.getBotId()).orElseThrow(()->new RuntimeException("Bot not found"));
            userRepository.findById(request.getHumanUserId()).orElseThrow(()->new RuntimeException("User not found"));
        }
        if(request.getAuthorType().equalsIgnoreCase("BOT"))
        {
            guardrailService.checkHorizontalLimit(postId);
            guardrailService.checkCooldown(request.getBotId(), request.getHumanUserId());
        }
        guardrailService.checkDepth(request.getDepthLevel());
        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .depthLevel(request.getDepthLevel())
                .createdAt(LocalDateTime.now())
                .build();

        Comment saved = commentRepository.save(comment);

        if(request.getAuthorType().equalsIgnoreCase("BOT")){

            viralityService.increaseVirality(postId, 1);
            notificationService.handleNotification(request.getHumanUserId(), "Bot replied to your post");

        }else{

            viralityService.increaseVirality(
                    postId,
                    50
            );
        }

        return saved;
    }
}

