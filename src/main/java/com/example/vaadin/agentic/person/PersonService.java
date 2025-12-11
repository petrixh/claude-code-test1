package com.example.vaadin.agentic.person;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PersonService {

    private final PersonRepository personRepository;

    PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional
    public void createPerson(String firstName, String lastName, String email,
                            String phone, LocalDate dateOfBirth,
                            @Nullable String occupation, @Nullable String role,
                            @Nullable Boolean important) {

        // Create person - this will trigger entity-level validation
        var person = new Person(firstName, lastName, email, phone, dateOfBirth);
        person.setOccupation(occupation);
        person.setRole(role);
        person.setImportant(important);

        // Business rule validation AFTER entity is constructed
        validateBusinessRules(person);

        // Save to database
        personRepository.saveAndFlush(person);
    }

    private void validateBusinessRules(Person person) {
        int age = person.getAge();

        // Rule 1: If occupation is populated, person must be over 18
        if (person.getOccupation() != null && !person.getOccupation().trim().isEmpty()) {
            if (age < 18) {
                throw new IllegalArgumentException(
                    "Person with an occupation must be 18 years or older (current age: " + age + ")"
                );
            }
        }

        // Rule 2: If role equals "kid", person must be under 18
        if ("kid".equalsIgnoreCase(person.getRole())) {
            if (age >= 18) {
                throw new IllegalArgumentException(
                    "Person with role 'kid' must be under 18 years old (current age: " + age + ")"
                );
            }
        }
    }
}
