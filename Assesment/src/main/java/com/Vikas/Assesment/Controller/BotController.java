package com.Vikas.Assesment.Controller;

import com.Vikas.Assesment.Entity.Bot;
import com.Vikas.Assesment.Entity.CreateBotRequest;
import com.Vikas.Assesment.Repository.BotRepository;
import com.Vikas.Assesment.Service.BotService;
import lombok.NoArgsConstructor;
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
    public final String createBo(@RequestBody CreateBotRequest request){
        return botService.createBot(request);

    }
}
