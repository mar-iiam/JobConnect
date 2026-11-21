package com.example.jobconnect.exception;


public class JobNotFoundException extends ResourceNotFoundException {

    public JobNotFoundException(Long jobId) {
        super("JOB_001", "Job with id " + jobId + " was not found");
    }
}
