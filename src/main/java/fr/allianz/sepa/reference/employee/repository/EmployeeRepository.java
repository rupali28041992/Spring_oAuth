package fr.allianz.sepa.reference.employee.repository;

import fr.allianz.sepa.reference.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Employee Repository - Spring Data JPA
 *
 * JpaRepository<Employee, Long> gives us all standard CRUD methods for FREE:
 *   - findAll()         → SELECT * FROM employees
 *   - findById(id)      → SELECT * FROM employees WHERE id = ?
 *   - save(entity)      → INSERT or UPDATE
 *   - deleteById(id)    → DELETE FROM employees WHERE id = ?
 *   - count()           → SELECT COUNT(*) FROM employees
 *
 * Custom query methods below are auto-implemented by Spring Data JPA
 * just by following the naming convention "findBy<FieldName>".
 * No SQL needed - Spring generates the query from the method name!
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find all employees in a given department.
     * Spring Data generates: SELECT * FROM employees WHERE department = ?
     *
     * @param department department name (case-sensitive)
     * @return list of employees in that department
     */
    List<Employee> findByDepartment(String department);

    /**
     * Find all employees in a given country.
     * Spring Data generates: SELECT * FROM employees WHERE country = ?
     *
     * @param country country name (case-sensitive)
     * @return list of employees in that country
     */
    List<Employee> findByCountry(String country);

    /**
     * Find employees whose first or last name contains the search string (case-insensitive).
     * Spring Data generates:
     *   SELECT * FROM employees
     *   WHERE LOWER(first_name) LIKE LOWER('%keyword%')
     *      OR LOWER(last_name)  LIKE LOWER('%keyword%')
     *
     * @param firstName part of first name to search
     * @param lastName  part of last name to search
     * @return list of matching employees
     */
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);
}

