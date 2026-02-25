package fr.allianz.sepa.reference.employee.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Employee JPA Entity
 *
 * Mapped to the "employees" table in the H2 in-memory database.
 * Hibernate auto-creates this table on startup (ddl-auto: create-drop).
 *
 * Lombok annotations:
 * - @Data           : generates getters, setters, equals, hashCode, toString
 * - @NoArgsConstructor : generates default constructor (required by JPA)
 * - @AllArgsConstructor: generates all-fields constructor
 * - @Builder        : enables Builder pattern for easy object creation
 */
@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    /**
     * Primary key - auto-incremented by the database (H2 IDENTITY strategy)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Employee first name - cannot be null, max 100 chars
     */
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /**
     * Employee last name - cannot be null, max 100 chars
     */
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * Employee email - must be unique, cannot be null
     */
    @Column(name = "email", nullable = false, unique = true, length = 200)
    private String email;

    /**
     * Department the employee belongs to
     */
    @Column(name = "department", nullable = false, length = 100)
    private String department;

    /**
     * Employee's job title
     */
    @Column(name = "job_title", length = 100)
    private String jobTitle;

    /**
     * Employee's salary
     */
    @Column(name = "salary")
    private Double salary;

    /**
     * City where employee is located
     */
    @Column(name = "city", length = 100)
    private String city;

    /**
     * Country where employee is located
     */
    @Column(name = "country", length = 100)
    private String country;
}

