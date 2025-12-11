package com.example.vaadin.agentic.person;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class PersonServiceTest {

    @Autowired
    PersonService personService;

    @Autowired
    PersonRepository personRepository;

    @Test
    public void person_is_created_with_all_required_fields() {
        var firstName = "John";
        var lastName = "Doe";
        var email = "john.doe@example.com";
        var phone = "(555) 123-4567";
        var dob = LocalDate.of(1990, 5, 15);

        personService.createPerson(firstName, lastName, email, phone, dob, null, null, null);

        var persons = personRepository.findAll();
        assertThat(persons).hasSize(1);

        var person = persons.get(0);
        assertThat(person.getFirstName()).isEqualTo(firstName);
        assertThat(person.getLastName()).isEqualTo(lastName);
        assertThat(person.getEmail()).isEqualTo(email);
        assertThat(person.getPhone()).isEqualTo(phone);
        assertThat(person.getDateOfBirth()).isEqualTo(dob);
        assertThat(person.getOccupation()).isNull();
        assertThat(person.getRole()).isNull();
        assertThat(person.getImportant()).isNull();
    }

    @Test
    public void person_is_created_with_optional_fields() {
        personService.createPerson(
            "Jane",
            "Smith",
            "jane@example.com",
            "555-123-4567",
            LocalDate.of(1985, 3, 20),
            "Engineer",
            "Developer",
            true
        );

        var person = personRepository.findAll().get(0);
        assertThat(person.getOccupation()).isEqualTo("Engineer");
        assertThat(person.getRole()).isEqualTo("Developer");
        assertThat(person.getImportant()).isTrue();
    }

    @Test
    public void first_name_cannot_be_empty() {
        assertThatThrownBy(() -> personService.createPerson(
            "",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            LocalDate.of(1990, 1, 1),
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("First name cannot be empty");
    }

    @Test
    public void first_name_cannot_exceed_max_length() {
        assertThatThrownBy(() -> personService.createPerson(
            "A".repeat(Person.FIRST_NAME_MAX_LENGTH + 1),
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            LocalDate.of(1990, 1, 1),
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("First name exceeds");
    }

    @Test
    public void last_name_cannot_be_empty() {
        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "",
            "test@example.com",
            "(555) 123-4567",
            LocalDate.of(1990, 1, 1),
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Last name cannot be empty");
    }

    @Test
    public void email_must_be_valid_format() {
        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "invalid-email",
            "(555) 123-4567",
            LocalDate.of(1990, 1, 1),
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Invalid email format");
    }

    @Test
    public void phone_must_be_valid_us_format() {
        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "123",
            LocalDate.of(1990, 1, 1),
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Invalid phone format");
    }

    @Test
    public void date_of_birth_cannot_be_null() {
        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            null,
            null, null, null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Date of birth is required");
    }

    @Test
    public void person_with_occupation_must_be_18_or_older() {
        var seventeenYearsAgo = LocalDate.now().minusYears(17);

        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            seventeenYearsAgo,
            "Engineer",
            null,
            null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Person with an occupation must be 18 years or older");
    }

    @Test
    public void person_aged_18_with_occupation_is_valid() {
        var eighteenYearsAgo = LocalDate.now().minusYears(18);

        personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            eighteenYearsAgo,
            "Engineer",
            null,
            null
        );

        assertThat(personRepository.findAll()).hasSize(1);
    }

    @Test
    public void person_with_role_kid_must_be_under_18() {
        var eighteenYearsAgo = LocalDate.now().minusYears(18);

        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            eighteenYearsAgo,
            null,
            "kid",
            null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Person with role 'kid' must be under 18 years old");
    }

    @Test
    public void person_aged_17_with_role_kid_is_valid() {
        var seventeenYearsAgo = LocalDate.now().minusYears(17);

        personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            seventeenYearsAgo,
            null,
            "kid",
            null
        );

        assertThat(personRepository.findAll()).hasSize(1);
    }

    @Test
    public void role_kid_is_case_insensitive() {
        var eighteenYearsAgo = LocalDate.now().minusYears(18);

        assertThatThrownBy(() -> personService.createPerson(
            "John",
            "Doe",
            "test@example.com",
            "(555) 123-4567",
            eighteenYearsAgo,
            null,
            "KID",
            null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Person with role 'kid' must be under 18 years old");
    }
}
