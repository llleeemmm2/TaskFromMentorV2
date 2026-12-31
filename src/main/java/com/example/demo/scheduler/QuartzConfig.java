package com.example.demo.scheduler;

import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail pingJobDetail() {
        return JobBuilder.newJob(PingJob.class)
                .withIdentity("pingJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger pingJobTrigger(JobDetail pingJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(pingJobDetail)
                .withIdentity("pingTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInMinutes(5)
                        .repeatForever())
                .build();
    }

    @Bean
    public JobDetail hourlyReportJobDetail() {
        return JobBuilder.newJob(HourlyReportJob.class)
                .withIdentity("hourlyReportJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger hourlyReportTrigger(JobDetail hourlyReportJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(hourlyReportJobDetail)
                .withIdentity("hourlyReportTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInHours(1)
                        .repeatForever())
                .build();
    }

    @Bean
    public JobDetail dailyDigestJobDetail() {
        return JobBuilder.newJob(DailyDigestJob.class)
                .withIdentity("dailyDigestJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger dailyDigestTrigger(JobDetail dailyDigestJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(dailyDigestJobDetail)
                .withIdentity("dailyDigestTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInHours(24)
                        .repeatForever())
                .build();
    }
}
