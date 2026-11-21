package com.example.jobconnect.dto.response;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "JobPageResponse", description = "Paginated list of jobs")
public abstract class JobPageResponse extends PageResponseDto<JobResponse> {

    private JobPageResponse() {
        super(null, 0, 0, 0, 0, false, false);
    }
}