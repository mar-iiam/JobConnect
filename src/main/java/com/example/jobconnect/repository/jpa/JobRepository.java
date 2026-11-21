package com.example.jobconnect.repository.jpa;

import com.example.jobconnect.model.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    /** Loads the job together with its employer in one query (needed for the ownership check). */
    @EntityGraph(attributePaths = {"employer"})
    Optional<Job> findWithEmployerById(Long id);

    /**
     * Search with optional filters. A null/empty filter is ignored.
     * Sorting and LIMIT/OFFSET come from the Pageable; the employer is
     * joined in the same query to avoid N+1 selects when mapping.
     */
    @EntityGraph(attributePaths = {"employer"})
    @Query(
            value = """
            SELECT j
            FROM Job j
            WHERE
                (COALESCE(:title, '') = ''
                    OR LOWER(j.title)
                    LIKE LOWER(CONCAT('%', :title, '%')))
            AND (COALESCE(:location, '') = ''
                    OR LOWER(j.location)
                    LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:minSalary IS NULL OR j.salary >= :minSalary)
            AND (:maxSalary IS NULL OR j.salary <= :maxSalary)
            """,
            countQuery = """
            SELECT COUNT(j)
            FROM Job j
            WHERE
                (COALESCE(:title, '') = ''
                    OR LOWER(j.title)
                    LIKE LOWER(CONCAT('%', :title, '%')))
            AND (COALESCE(:location, '') = ''
                    OR LOWER(j.location)
                    LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:minSalary IS NULL OR j.salary >= :minSalary)
            AND (:maxSalary IS NULL OR j.salary <= :maxSalary)
            """
    )
    Page<Job> searchJobs(
            @Param("title") String title,
            @Param("location") String location,
            @Param("minSalary") BigDecimal minSalary,
            @Param("maxSalary") BigDecimal maxSalary,
            Pageable pageable
    );

    /** Calls the MySQL procedure created in V4__jobs_table_and_count_procedure.sql. */
    @Procedure(
            procedureName = "count_jobs_by_employer",
            outputParameterName = "p_job_count"
    )
    Long countJobsByEmployer(
            @Param("p_employer_id") Long employerId
    );
}
