package com.Vikas.Assesment.Service;

import com.Vikas.Assesment.Entity.Bot;
import com.Vikas.Assesment.Entity.CreateBotRequest;
import com.Vikas.Assesment.Repository.BotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BotService {

    private final BotRepository botRepository;

    public String createBot(CreateBotRequest request){
        Bot bot=Bot.builder().name(request.getName()).personaDescription(request.getPersonaDescription()).build();
        botRepository.save(bot);
        return "Bot created successfully";
    }
}
