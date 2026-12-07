-- V5__employment_type_as_string.sql
--
-- jobs.employment_type was stored as the enum ordinal (0, 1, 2, 3), so inserting
-- or reordering an EmploymentType value would silently change existing rows.
-- Store the enum name instead (Job.employmentType is now @Enumerated(STRING)).

ALTER TABLE jobs MODIFY employment_type VARCHAR(20);

-- Ordinals as they were when this migration was written (see V4):
UPDATE jobs
SET employment_type = CASE employment_type
                          WHEN '0' THEN 'FULL_TIME'
                          WHEN '1' THEN 'PART_TIME'
                          WHEN '2' THEN 'CONTRACT'
                          WHEN '3' THEN 'INTERNSHIP'
                      END
WHERE employment_type IN ('0', '1', '2', '3');
