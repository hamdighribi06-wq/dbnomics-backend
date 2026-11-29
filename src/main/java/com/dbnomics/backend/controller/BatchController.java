package com.dbnomics.backend.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
public class BatchController {
    private final JobLauncher jobLauncher; private final JobExplorer jobExplorer;
    private final Job sequentialJob; private final Job chunkJob;
    public BatchController(JobLauncher jobLauncher, JobExplorer jobExplorer, Job sequentialJob, Job chunkJob) {
        this.jobLauncher=jobLauncher; this.jobExplorer=jobExplorer; this.sequentialJob=sequentialJob; this.chunkJob=chunkJob;
    }
    @PostMapping("/sequential") public Map<String,Object> runSequential() throws Exception { return launch(sequentialJob); }
    @PostMapping("/chunk") public Map<String,Object> runChunk() throws Exception { return launch(chunkJob); }
    private Map<String,Object> launch(Job job) throws Exception {
        JobExecution execution=jobLauncher.run(job,new JobParametersBuilder()
                .addLong("requestedAt", Instant.now().toEpochMilli()).toJobParameters());
        return Map.of("executionId",execution.getId(),"jobName",execution.getJobInstance().getJobName(),"status",execution.getStatus().toString());
    }
    @GetMapping("/executions") public Map<String,Object> executions() {
        var list=jobExplorer.getJobInstances("sequentialJob",0,20).stream().flatMap(i -> jobExplorer.getJobExecutions(i).stream())
                .toList();
        var chunks=jobExplorer.getJobInstances("chunkJob",0,20).stream().flatMap(i -> jobExplorer.getJobExecutions(i).stream()).toList();
        var all=java.util.stream.Stream.concat(list.stream(),chunks.stream()).sorted((a,b)->b.getId().compareTo(a.getId())).limit(40)
                .map(e -> Map.of("executionId",e.getId(),"jobName",e.getJobInstance().getJobName(),"status",e.getStatus().toString(),"startTime",String.valueOf(e.getStartTime()),"endTime",String.valueOf(e.getEndTime()))).toList();
        return Map.of("executions",all);
    }
    @GetMapping("/executions/{id}") public Map<String,Object> execution(@PathVariable long id) {
        JobExecution e=jobExplorer.getJobExecution(id);
        if(e==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Execution introuvable");
        return Map.of("executionId",e.getId(),"jobName",e.getJobInstance().getJobName(),"status",e.getStatus().toString(),"exitCode",e.getExitStatus().getExitCode(),"exitDescription",e.getExitStatus().getExitDescription());
    }
}
