package com.Vikas.RedisGuard.Controller;

import com.Vikas.RedisGuard.Entity.Bot;
import com.Vikas.RedisGuard.Entity.CreateBotRequest;
import com.Vikas.RedisGuard.Service.BotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bots")
@RequiredArgsConstructor
public class BotController {
    private final BotService botService;
    @PostMapping
    public final Bot createBo(@RequestBody CreateBotRequest request){
        return botService.createBot(request);

    }
}
