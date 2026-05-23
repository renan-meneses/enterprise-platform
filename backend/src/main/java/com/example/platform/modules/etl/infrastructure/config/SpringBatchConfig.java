package com.example.platform.modules.etl.infrastructure.config;

import com.example.platform.modules.etl.application.services.EtlJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class SpringBatchConfig {

    private final EtlJobService etlJobService;

    @Bean
    public Job weatherJob(JobRepository jobRepository, Step weatherStep) {
        return new JobBuilder("weatherEtlJob", jobRepository)
                .start(weatherStep)
                .build();
    }

    @Bean
    public Job financeJob(JobRepository jobRepository, Step financeStep) {
        return new JobBuilder("financeEtlJob", jobRepository)
                .start(financeStep)
                .build();
    }

    @Bean
    public Job productsJob(JobRepository jobRepository, Step productsStep) {
        return new JobBuilder("productsEtlJob", jobRepository)
                .start(productsStep)
                .build();
    }

    @Bean
    public Job holidaysJob(JobRepository jobRepository, Step holidaysStep) {
        return new JobBuilder("holidaysEtlJob", jobRepository)
                .start(holidaysStep)
                .build();
    }

    @Bean
    public Step weatherStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("weatherStep", jobRepository)
                .tasklet(weatherTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step financeStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("financeStep", jobRepository)
                .tasklet(financeTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step productsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("productsStep", jobRepository)
                .tasklet(productsTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step holidaysStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("holidaysStep", jobRepository)
                .tasklet(holidaysTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Tasklet weatherTasklet() {
        return (contribution, chunkContext) -> {
            UUID jobDefinitionId = UUID.fromString(
                    chunkContext.getStepContext().getJobParameters().get("jobDefinitionId").toString());
            etlJobService.executeJob(jobDefinitionId, "SCHEDULED");
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Tasklet financeTasklet() {
        return (contribution, chunkContext) -> {
            UUID jobDefinitionId = UUID.fromString(
                    chunkContext.getStepContext().getJobParameters().get("jobDefinitionId").toString());
            etlJobService.executeJob(jobDefinitionId, "SCHEDULED");
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Tasklet productsTasklet() {
        return (contribution, chunkContext) -> {
            UUID jobDefinitionId = UUID.fromString(
                    chunkContext.getStepContext().getJobParameters().get("jobDefinitionId").toString());
            etlJobService.executeJob(jobDefinitionId, "SCHEDULED");
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Tasklet holidaysTasklet() {
        return (contribution, chunkContext) -> {
            UUID jobDefinitionId = UUID.fromString(
                    chunkContext.getStepContext().getJobParameters().get("jobDefinitionId").toString());
            etlJobService.executeJob(jobDefinitionId, "SCHEDULED");
            return RepeatStatus.FINISHED;
        };
    }
}
