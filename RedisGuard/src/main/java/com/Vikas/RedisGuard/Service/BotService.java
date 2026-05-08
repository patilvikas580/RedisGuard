package com.Vikas.RedisGuard.Service;

import com.Vikas.RedisGuard.Entity.Bot;
import com.Vikas.RedisGuard.Entity.CreateBotRequest;
import com.Vikas.RedisGuard.Repository.BotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BotService {

    private final BotRepository botRepository;

    public Bot createBot(CreateBotRequest request){
        Bot bot=Bot.builder().name(request.getName()).personaDescription(request.getPersonaDescription()).build();
        return botRepository.save(bot);
    }
}
