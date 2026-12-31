package com.example.demo.scheduler;

import com.example.messaging_client.MessagingClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PingJob implements Job {
    private final MessagingClient messagingClient;

    @Override
    public void execute(JobExecutionContext context) {
        boolean isAlive = messagingClient.ping();
        if (isAlive) {
            log.info("Ping check: MessagingService is available");
        } else {
            log.warn("Ping check: MessagingService is unavailable!");
        }
    }
}