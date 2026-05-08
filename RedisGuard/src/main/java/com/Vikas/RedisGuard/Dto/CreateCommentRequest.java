package com.Vikas.RedisGuard.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateCommentRequest {

    private Long authorId;
    private String authorType;
    @NotBlank
    private String content;
    private Long parentCommentId;
    private Long humanUserId;
    private Long botId;
}
