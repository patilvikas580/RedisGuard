package com.Vikas.RedisGuard.Service;

import com.Vikas.RedisGuard.Dto.CreateCommentRequest;
import com.Vikas.RedisGuard.Entity.Comment;
import com.Vikas.RedisGuard.Exceptions.TooManyRequestsException;
import com.Vikas.RedisGuard.Repository.BotRepository;
import com.Vikas.RedisGuard.Repository.CommentRepository;
import com.Vikas.RedisGuard.Repository.PostRepository;
import com.Vikas.RedisGuard.Repository.UserRepository;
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
    private final PostService postService;

    @Transactional
    public Comment addComment(Long postId, CreateCommentRequest request) {

        // ── Step 1: Validate post and author (pure DB reads, no side effects) ──
        postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post Not Found"));

        if ("HUMAN".equalsIgnoreCase(request.getAuthorType())) {
            userRepository.findById(request.getAuthorId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        if ("BOT".equalsIgnoreCase(request.getAuthorType())) {
            botRepository.findById(request.getBotId())
                    .orElseThrow(() -> new RuntimeException("Bot not found"));
            userRepository.findById(request.getHumanUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        // ── Step 2: Check depth FIRST — pure DB read, zero Redis side effects ──
        // If this throws, nothing has been written to Redis yet, so no rollback needed.
        Integer depth = postService.calculateDepth(request.getParentCommentId());
        if (depth > 20) {
            throw new TooManyRequestsException("Maximum depth exceeded");
        }

        // ── Step 3: Redis guardrails — only reached if depth is valid ──
        // Order matters: horizontal cap first, then cooldown.
        // If cooldown throws after horizontal cap succeeded, we must undo the increment.
        if ("BOT".equalsIgnoreCase(request.getAuthorType())) {
            guardrailService.checkHorizontalLimit(postId); // atomically increments counter

            try {
                guardrailService.checkCooldown(request.getBotId(), request.getHumanUserId()); // atomic SET NX
            } catch (Exception cooldownEx) {
                // Cooldown rejected — undo the horizontal counter increment
                guardrailService.decrementBotCount(postId);
                throw cooldownEx;
            }
        }

        // ── Step 4: Persist to DB ──
        // If DB save fails after Redis writes, decrement the bot counter.
        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .depthLevel(depth)
                .parentCommentId(request.getParentCommentId())
                .createdAt(LocalDateTime.now())
                .build();

        Comment saved;
        try {
            saved = commentRepository.save(comment);
        } catch (Exception dbEx) {
            if ("BOT".equalsIgnoreCase(request.getAuthorType())) {
                guardrailService.decrementBotCount(postId);
                // Note: the cooldown key cannot be un-set (Redis SET NX has no safe rollback).
                // This is acceptable — a DB failure is infrastructure-level, not a guardrail rejection.
            }
            throw dbEx;
        }

        // ── Step 5: Post-save side effects (virality + notifications) ──
        if ("BOT".equalsIgnoreCase(request.getAuthorType())) {
            viralityService.increaseVirality(postId, 1);
            notificationService.handleNotification(request.getHumanUserId(), "Bot replied to your post");
        } else {
            viralityService.increaseVirality(postId, 50);
        }

        return saved;
    }
}