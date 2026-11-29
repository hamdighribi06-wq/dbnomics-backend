package com.dbnomics.backend.config;

import com.dbnomics.backend.entity.Observation;
import com.dbnomics.backend.service.IngestionService;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {
    @Bean
    public Job sequentialJob(JobRepository jobRepository, Step sequentialStep) {
        return new JobBuilder("sequentialJob", jobRepository).start(sequentialStep).build();
    }
    @Bean
    public Step sequentialStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                              IngestionService ingestionService) {
        return new StepBuilder("sequentialStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    var observations = ingestionService.fetchProcessed();
                    for (Observation observation : observations) ingestionService.upsert(observation);
                    contribution.incrementWriteCount(observations.size());
                    return org.springframework.batch.repeat.RepeatStatus.FINISHED;
                }, transactionManager).build();
    }
    @Bean
    public Job chunkJob(JobRepository jobRepository, Step chunkStep) {
        return new JobBuilder("chunkJob", jobRepository).start(chunkStep).build();
    }
    @Bean
    public Step chunkStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                         ItemReader<Observation> observationReader, ItemWriter<Observation> observationWriter) {
        return new StepBuilder("chunkStep", jobRepository)
                .<Observation, Observation>chunk(100, transactionManager)
                .reader(observationReader)
                .processor(item -> item)
                .writer(observationWriter)
                .build();
    }
    @Bean
    @StepScope
    public ItemReader<Observation> observationReader(IngestionService ingestionService) {
        return new ListItemReader<>(ingestionService.fetchProcessed());
    }
    @Bean
    public ItemWriter<Observation> observationWriter(IngestionService ingestionService) {
        return chunk -> chunk.getItems().forEach(ingestionService::upsert);
    }
}
