package com.whatsappbot.domain.schedulers;

import com.whatsappbot.net.client.ValidClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ValidScheduler {
    private final ValidClient validClient;
    private final ConfigurableApplicationContext context;

    @Scheduled(fixedRate = 30000)
    public void schedule() {
        if (validClient.isValid()){
            return;
        }
        log.error("Client is not valid, closing context");

        try {
            context.close();
        }catch (Exception e){
            log.error("Error while closing context", e);
        }

        System.exit(0);
    }
}
