-- V4__jobs_table_and_count_procedure.sql
--
-- Until now the `jobs` table and the `count_jobs_by_employer` procedure only
-- existed in databases where Hibernate (ddl-auto=update) or a manual script
-- created them. This migration makes them part of the versioned schema so a
-- fresh database (or prod, where ddl-auto=validate) has them too.
--
-- IF NOT EXISTS / DROP IF EXISTS keep it safe on dev databases that already
-- have the table and procedure.

CREATE TABLE IF NOT EXISTS jobs (
                                    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    title           VARCHAR(255),
                                    description     VARCHAR(255),
                                    skills          VARCHAR(255),
                                    salary          DECIMAL(38, 2),
                                    location        VARCHAR(255),
    -- EmploymentType is stored as its ordinal (no @Enumerated on Job):
    -- 0 = FULL_TIME, 1 = PART_TIME, 2 = CONTRACT, 3 = INTERNSHIP
                                    employment_type TINYINT,
                                    employer_id     BIGINT,
                                    CONSTRAINT fk_jobs_employer
                                        FOREIGN KEY (employer_id) REFERENCES employers (id)
);

-- Used by JobRepository.countJobsByEmployer (@Procedure)
DROP PROCEDURE IF EXISTS count_jobs_by_employer;

CREATE PROCEDURE count_jobs_by_employer(
    IN  p_employer_id BIGINT,
    OUT p_job_count   BIGINT
)
BEGIN
    SELECT COUNT(*)
    INTO p_job_count
    FROM jobs
    WHERE employer_id = p_employer_id;
END;
