package com.example.jobconnect.model.entity;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
@Data
@Entity
@Table(name = "jobs")
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private String skills;

    private BigDecimal salary;

    private String location;

    // Stored by name (see V5 migration) so adding or reordering enum values
    // never changes the meaning of existing rows. VARCHAR rather than a MySQL
    // ENUM column so a new value needs no schema change.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "employment_type", length = 20)
    private EmploymentType employmentType;

    @ManyToOne
    @JoinColumn(name = "employer_id")
    private Employer employer;

    public Job(
            String title,
            String description,
            String skills,
            BigDecimal salary,
            String location,
            EmploymentType employmentType){

        this.title = title;
        this.description = description;
        this.skills = skills;
        this.salary = salary;
        this.location = location;
        this.employmentType=employmentType;
    }



}