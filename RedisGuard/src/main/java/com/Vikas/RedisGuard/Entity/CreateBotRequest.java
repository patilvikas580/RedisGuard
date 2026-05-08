package com.Vikas.RedisGuard.Entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBotRequest {

    private String name;
    private String personaDescription;
}
