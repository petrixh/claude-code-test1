# Implementation Plan: Person Form Feature

## Overview
Implement a new "person" feature with a comprehensive form including validation at multiple layers (UI, Entity, Service) and business logic rules for age-based validation.

## Requirements Summary
- **Form fields**: firstName, lastName, email, phone, dateOfBirth (required); occupation, role, important (optional)
- **Validation**: Field format validation, length constraints, required field checks
- **Business Rules**:
  1. If occupation is populated, person must be 18+ years old
  2. If role equals "kid", person must be under 18 years old
- **UI Behaviors**: Save button (validate + persist + notify), Cancel button (reset form)

## User Decisions
- Package name: `person`
- Route path: `/person`
- Menu title: "Person Form"
- Menu order: 1

## Files to Create

### 1. Person.java (Entity)
**Path**: `/Users/deb/git/claude-code-test1/src/main/java/com/example/vaadin/agentic/person/Person.java`

**Key implementation points**:
- Define validation constants at top (FIRST_NAME_MAX_LENGTH = 50, LAST_NAME_MAX_LENGTH = 150, etc.)
- Define regex patterns: EMAIL_PATTERN, PHONE_PATTERN (accepts `(XXX) XXX-XXXX` or `XXX-XXX-XXXX`)
- All fields with `@Column` annotations, nullable for optional fields
- Validation in every setter throwing `IllegalArgumentException`:
  - firstName/lastName: non-empty, max length check
  - email: non-empty, regex validation, max length
  - phone: non-empty, regex validation
  - dateOfBirth: non-null, not in future
  - occupation/role: max length if provided
- Add package-private `getAge()` method: `Period.between(dateOfBirth, LocalDate.now()).getYears()`
- Follow Task.java pattern for equals/hashCode (ID-based)
- Protected no-arg constructor for Hibernate

### 2. PersonRepository.java
**Path**: `/Users/deb/git/claude-code-test1/src/main/java/com/example/vaadin/agentic/person/PersonRepository.java`

**Key implementation points**:
- Package-private interface (no `public` modifier)
- Extends `JpaRepository<Person, Long>` and `JpaSpecificationExecutor<Person>`
- No custom methods needed

### 3. PersonService.java
**Path**: `/Users/deb/git/claude-code-test1/src/main/java/com/example/vaadin/agentic/person/PersonService.java`

**Key implementation points**:
- `@Service` annotation
- Constructor injection of PersonRepository
- `@Transactional` on createPerson() method
- Method signature: `createPerson(String firstName, String lastName, String email, String phone, LocalDate dateOfBirth, @Nullable String occupation, @Nullable String role, @Nullable Boolean important)`
- Create Person instance (triggers entity validation)
- Call private `validateBusinessRules(Person)` method:
  - If occupation is not empty and age < 18: throw IllegalArgumentException
  - If role equals "kid" (case-insensitive) and age >= 18: throw IllegalArgumentException
- Use `saveAndFlush()` to persist

### 4. PersonFormView.java
**Path**: `/Users/deb/git/claude-code-test1/src/main/java/com/example/vaadin/agentic/person/ui/PersonFormView.java`

**Key implementation points**:
- Annotations: `@Route("person")`, `@PageTitle("Person Form")`, `@Menu(order = 1, icon = "vaadin:user", title = "Person Form")`
- Extends `Main`
- Field components:
  - TextField for firstName, lastName (with setRequiredIndicatorVisible, maxLength from Person constants)
  - EmailField for email
  - TextField for phone (with helper text showing format)
  - DatePicker for dateOfBirth
  - TextField for occupation, role (with helper text explaining business rules)
  - Checkbox for important
- Buttons: Save (primary variant), Cancel
- Use FormLayout with 2-column responsive layout
- Use ViewToolbar with buttons
- `savePerson()` method:
  - Validate required fields at UI level (quick feedback)
  - Wrap service call in try-catch
  - Catch IllegalArgumentException → show error notification (NotificationVariant.LUMO_ERROR)
  - On success → clear form, show success notification (NotificationVariant.LUMO_SUCCESS)
- `clearForm()` method: clear all fields, focus on firstName
- Helper method `getOptionalValue(TextField)` to handle null/empty optional fields

### 5. PersonServiceTest.java
**Path**: `/Users/deb/git/claude-code-test1/src/test/java/com/example/vaadin/agentic/person/PersonServiceTest.java`

**Key implementation points**:
- Annotations: `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)`, `@Transactional`
- `@Autowired` PersonService and PersonRepository
- Test coverage:
  1. Happy path: create person with all required fields
  2. Happy path: create person with optional fields
  3. Validation: firstName/lastName cannot be empty
  4. Validation: firstName cannot exceed max length
  5. Validation: email must be valid format
  6. Validation: phone must be valid US format
  7. Validation: dateOfBirth cannot be null
  8. Business rule: person with occupation must be 18+ (test with 17yo → fail, 18yo → pass)
  9. Business rule: person with role "kid" must be under 18 (test with 18yo → fail, 17yo → pass)
  10. Business rule: role "kid" is case-insensitive
- Use `assertThatThrownBy()` for exception testing
- Use `assertThat()` for positive assertions

## Implementation Sequence

1. Create Person.java (entity foundation)
2. Create PersonRepository.java (data access)
3. Create PersonService.java (business logic)
4. Create PersonServiceTest.java (verify logic)
5. Run tests: `./mvnw test -Dtest=PersonServiceTest`
6. Create PersonFormView.java (UI)
7. Manual testing: `./mvnw spring-boot:run` → http://localhost:8080/person

## Critical Patterns to Follow

**From Task.java**:
- Validation in entity setters using IllegalArgumentException
- Constants for validation limits
- Protected no-arg constructor for Hibernate
- ID-based equals/hashCode

**From TaskService.java**:
- Constructor injection (no @Autowired on fields)
- @Transactional for write operations
- saveAndFlush() for immediate persistence

**From TaskListView.java**:
- NO Vaadin Binder (direct field value collection)
- Notification.show() for user feedback
- Clear form fields after successful operation
- Use ViewToolbar for header with actions

**Architecture Requirements**:
- Business logic MUST be in PersonService, NOT in UI
- Three validation layers: UI (empty checks) → Entity (format/constraints) → Service (business rules)
- All exceptions propagate as IllegalArgumentException

## Validation Patterns

**Email regex**: `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`
**Phone regex**: `^\(?\\d{3}\)?[- ]?\\d{3}[- ]?\\d{4}$` (accepts `(555) 123-4567` or `555-123-4567`)
**Age calculation**: `Period.between(dateOfBirth, LocalDate.now()).getYears()`

## Testing Checklist

After implementation, verify:
- [ ] All tests pass: `./mvnw test -Dtest=PersonServiceTest`
- [ ] Form displays at http://localhost:8080/person
- [ ] "Person Form" appears in navigation menu
- [ ] Required field validation works (empty form submission)
- [ ] Email format validation works (try "invalid-email")
- [ ] Phone format validation works (try "123")
- [ ] Business rule 1: 17yo with occupation fails
- [ ] Business rule 2: 18yo with role "kid" fails
- [ ] Success case: 25yo with valid data succeeds
- [ ] Cancel button clears form
- [ ] Save shows success notification
- [ ] Validation errors show error notifications
