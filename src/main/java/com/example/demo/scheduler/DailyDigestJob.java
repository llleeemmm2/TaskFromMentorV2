package com.example.demo.scheduler;

import com.example.demo.repository.UserRepository;
import com.example.messaging_client.MessagingClient;
import com.example.messaging_client.SendEmailClientRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyDigestJob implements Job {
    private final UserRepository userRepository;
    private final MessagingClient messagingClient;

    @Value("${app.notification-email}")
    private String notificationEmail;

    @Override
    public void execute(JobExecutionContext context) {
        long usersCount = userRepository.count();
        try {
            messagingClient.sendEmail(new SendEmailClientRequest(
                    notificationEmail,
                    "Ежедневный отчёт по пользователям",
                    "Всего пользователей в системе на текущий момент: " + usersCount
            ));
            log.info("Daily digest email sent successfully");
        } catch (Exception e) {
            log.error("Failed to send daily digest email: {}", e.getMessage());
        }
    }
}
