package com.Vikas.Assesment.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreatePostRequest {
    private int authorId;
    private String authorType;
    @NotBlank
    private String content;
}
