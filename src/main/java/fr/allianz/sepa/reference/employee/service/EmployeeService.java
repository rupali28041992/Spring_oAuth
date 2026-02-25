package fr.allianz.sepa.reference.employee.service;

import fr.allianz.sepa.reference.employee.dto.EmployeeDto;
import fr.allianz.sepa.reference.employee.entity.Employee;
import fr.allianz.sepa.reference.employee.repository.EmployeeRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Employee Service - Business Logic Layer
 *
 * Responsibilities:
 * 1. Talks to the Repository (data layer)
 * 2. Maps Entities → DTOs before returning to the Controller
 * 3. Seeds dummy data into H2 on application startup (@PostConstruct)
 *
 * Layer flow:
 *   Controller → Service → Repository → H2 Database
 *       ↑ DTO       ↑ Entity
 *
 * The Controller never sees Entity objects.
 * The Repository never sees DTO objects.
 * The Service acts as the bridge.
 */
@Service
public class EmployeeService {

    /**
     * Spring injects the repository via constructor injection.
     * Constructor injection is preferred over @Autowired field injection because:
     * - Makes dependencies explicit
     * - Easier to unit test (can pass mock in constructor)
     * - Immutable (final field)
     */
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DATA SEEDING
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * @PostConstruct: This method runs ONCE automatically after Spring
     * creates and wires up this bean (after constructor + dependency injection).
     *
     * Here we seed 10 dummy employees into the H2 in-memory database.
     * H2 is empty on every startup, so we always seed fresh data.
     */
    @PostConstruct
    public void seedData() {
        // Only seed if DB is empty (prevents duplicate seeding during tests)
        if (employeeRepository.count() > 0) return;

        employeeRepository.saveAll(List.of(
            Employee.builder()
                .firstName("Alice").lastName("Martin")
                .email("alice.martin@allianz.fr").department("Engineering")
                .jobTitle("Senior Java Developer").salary(85000.0)
                .city("Paris").country("France").build(),

            Employee.builder()
                .firstName("Bob").lastName("Dupont")
                .email("bob.dupont@allianz.fr").department("Engineering")
                .jobTitle("DevOps Engineer").salary(78000.0)
                .city("Lyon").country("France").build(),

            Employee.builder()
                .firstName("Clara").lastName("Schneider")
                .email("clara.schneider@allianz.de").department("Finance")
                .jobTitle("Financial Analyst").salary(72000.0)
                .city("Berlin").country("Germany").build(),

            Employee.builder()
                .firstName("David").lastName("Rossi")
                .email("david.rossi@allianz.it").department("HR")
                .jobTitle("HR Manager").salary(68000.0)
                .city("Rome").country("Italy").build(),

            Employee.builder()
                .firstName("Elena").lastName("Garcia")
                .email("elena.garcia@allianz.es").department("Engineering")
                .jobTitle("Frontend Developer").salary(70000.0)
                .city("Madrid").country("Spain").build(),

            Employee.builder()
                .firstName("Frank").lastName("Müller")
                .email("frank.muller@allianz.de").department("Security")
                .jobTitle("Security Architect").salary(95000.0)
                .city("Munich").country("Germany").build(),

            Employee.builder()
                .firstName("Grace").lastName("Leclerc")
                .email("grace.leclerc@allianz.fr").department("Finance")
                .jobTitle("Risk Manager").salary(80000.0)
                .city("Paris").country("France").build(),

            Employee.builder()
                .firstName("Hiro").lastName("Tanaka")
                .email("hiro.tanaka@allianz.jp").department("Engineering")
                .jobTitle("Cloud Architect").salary(105000.0)
                .city("Tokyo").country("Japan").build(),

            Employee.builder()
                .firstName("Isabelle").lastName("Petit")
                .email("isabelle.petit@allianz.fr").department("HR")
                .jobTitle("Talent Acquisition Specialist").salary(62000.0)
                .city("Bordeaux").country("France").build(),

            Employee.builder()
                .firstName("James").lastName("Wilson")
                .email("james.wilson@allianz.uk").department("Security")
                .jobTitle("Penetration Tester").salary(88000.0)
                .city("London").country("United Kingdom").build()
        ));

        System.out.println("✅ Employee data seeded: " + employeeRepository.count() + " records loaded into H2");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SERVICE METHODS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Fetch all employees.
     *
     * Flow: Repository.findAll() → List<Entity> → map each to DTO → List<DTO>
     *
     * @return list of all employees as DTOs
     */
    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::toDto)   // Entity → DTO conversion
                .toList();
    }

    /**
     * Fetch one employee by ID.
     *
     * @param id employee primary key
     * @return Optional<EmployeeDto> - empty if not found
     */
    public Optional<EmployeeDto> getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .map(this::toDto);  // Entity → DTO, only if present
    }

    /**
     * Fetch all employees by department.
     *
     * @param department department name
     * @return list of employees in that department
     */
    public List<EmployeeDto> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department)
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Fetch all employees by country.
     *
     * @param country country name
     * @return list of employees in that country
     */
    public List<EmployeeDto> getEmployeesByCountry(String country) {
        return employeeRepository.findByCountry(country)
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Search employees by name (first name or last name, case-insensitive).
     *
     * @param keyword search term
     * @return list of matching employees
     */
    public List<EmployeeDto> searchByName(String keyword) {
        return employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(keyword, keyword)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE MAPPER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Maps an Employee Entity → Employee DTO.
     *
     * This is intentionally kept private — only the Service knows how to map.
     * The Controller gets only DTOs; it never sees the Entity structure.
     *
     * fullName is a computed field: not stored in DB, calculated here.
     *
     * @param entity the Employee entity from the database
     * @return EmployeeDto to be returned in the API response
     */
    private EmployeeDto toDto(Employee entity) {
        return EmployeeDto.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .fullName(entity.getFirstName() + " " + entity.getLastName())  // computed field
                .email(entity.getEmail())
                .department(entity.getDepartment())
                .jobTitle(entity.getJobTitle())
                .salary(entity.getSalary())
                .city(entity.getCity())
                .country(entity.getCountry())
                .build();
    }
}

