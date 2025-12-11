package com.example.vaadin.agentic.person;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

@Entity
@Table(name = "person")
public class Person {

    public static final int FIRST_NAME_MAX_LENGTH = 50;
    public static final int LAST_NAME_MAX_LENGTH = 150;
    public static final int EMAIL_MAX_LENGTH = 255;
    public static final int PHONE_MAX_LENGTH = 20;
    public static final int OCCUPATION_MAX_LENGTH = 100;
    public static final int ROLE_MAX_LENGTH = 50;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\(?\\d{3}\\)?[- ]?\\d{3}[- ]?\\d{4}$"
    );

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "person_id")
    private Long id;

    @Column(name = "first_name", nullable = false, length = FIRST_NAME_MAX_LENGTH)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = LAST_NAME_MAX_LENGTH)
    private String lastName;

    @Column(name = "email", nullable = false, length = EMAIL_MAX_LENGTH)
    private String email;

    @Column(name = "phone", nullable = false, length = PHONE_MAX_LENGTH)
    private String phone;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "occupation", length = OCCUPATION_MAX_LENGTH)
    @Nullable
    private String occupation;

    @Column(name = "role", length = ROLE_MAX_LENGTH)
    @Nullable
    private String role;

    @Column(name = "important")
    @Nullable
    private Boolean important;

    protected Person() {
        // For Hibernate
    }

    public Person(String firstName, String lastName, String email, String phone, LocalDate dateOfBirth) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setDateOfBirth(dateOfBirth);
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        if (firstName.length() > FIRST_NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("First name exceeds " + FIRST_NAME_MAX_LENGTH + " characters");
        }
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        if (lastName.length() > LAST_NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("Last name exceeds " + LAST_NAME_MAX_LENGTH + " characters");
        }
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (email.length() > EMAIL_MAX_LENGTH) {
            throw new IllegalArgumentException("Email exceeds " + EMAIL_MAX_LENGTH + " characters");
        }
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be empty");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Invalid phone format. Use: (XXX) XXX-XXXX or XXX-XXX-XXXX");
        }
        this.phone = phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        this.dateOfBirth = dateOfBirth;
    }

    public @Nullable String getOccupation() {
        return occupation;
    }

    public void setOccupation(@Nullable String occupation) {
        if (occupation != null && occupation.length() > OCCUPATION_MAX_LENGTH) {
            throw new IllegalArgumentException("Occupation exceeds " + OCCUPATION_MAX_LENGTH + " characters");
        }
        this.occupation = occupation;
    }

    public @Nullable String getRole() {
        return role;
    }

    public void setRole(@Nullable String role) {
        if (role != null && role.length() > ROLE_MAX_LENGTH) {
            throw new IllegalArgumentException("Role exceeds " + ROLE_MAX_LENGTH + " characters");
        }
        this.role = role;
    }

    public @Nullable Boolean getImportant() {
        return important;
    }

    public void setImportant(@Nullable Boolean important) {
        this.important = important;
    }

    int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        Person other = (Person) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
