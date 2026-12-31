package com.example.demo.scheduler;

import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HourlyReportJob implements Job {
    private final UserRepository userRepository;

    @Override
    public void execute(JobExecutionContext context) {
        long usersCount = userRepository.count();
        log.info("Hourly check: total users in database = {}", usersCount);
    }
}
