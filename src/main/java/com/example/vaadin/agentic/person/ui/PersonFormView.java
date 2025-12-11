package com.example.vaadin.agentic.person.ui;

import com.example.vaadin.agentic.base.ui.component.ViewToolbar;
import com.example.vaadin.agentic.person.Person;
import com.example.vaadin.agentic.person.PersonService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route("person")
@PageTitle("Person Form")
@Menu(order = 1, icon = "vaadin:user", title = "Person Form")
class PersonFormView extends Main {

    private final PersonService personService;

    private final TextField firstName;
    private final TextField lastName;
    private final EmailField email;
    private final TextField phone;
    private final DatePicker dateOfBirth;
    private final TextField occupation;
    private final TextField role;
    private final Checkbox important;

    private final Button saveBtn;
    private final Button cancelBtn;

    PersonFormView(PersonService personService) {
        this.personService = personService;

        // Initialize form fields with sentence case labels
        firstName = new TextField("First name");
        firstName.setRequiredIndicatorVisible(true);
        firstName.setMaxLength(Person.FIRST_NAME_MAX_LENGTH);
        firstName.setPlaceholder("Enter first name");

        lastName = new TextField("Last name");
        lastName.setRequiredIndicatorVisible(true);
        lastName.setMaxLength(Person.LAST_NAME_MAX_LENGTH);
        lastName.setPlaceholder("Enter last name");

        email = new EmailField("Email");
        email.setRequiredIndicatorVisible(true);
        email.setMaxLength(Person.EMAIL_MAX_LENGTH);
        email.setPlaceholder("name@example.com");
        email.setErrorMessage("Invalid email format");

        phone = new TextField("Phone");
        phone.setRequiredIndicatorVisible(true);
        phone.setMaxLength(Person.PHONE_MAX_LENGTH);
        phone.setPlaceholder("(XXX) XXX-XXXX");
        phone.setHelperText("Format: (XXX) XXX-XXXX or XXX-XXX-XXXX");

        dateOfBirth = new DatePicker("Date of birth");
        dateOfBirth.setRequiredIndicatorVisible(true);
        dateOfBirth.setPlaceholder("MM/DD/YYYY");

        occupation = new TextField("Occupation");
        occupation.setMaxLength(Person.OCCUPATION_MAX_LENGTH);
        occupation.setPlaceholder("Optional");
        occupation.setHelperText("Person with occupation must be 18 or older");

        role = new TextField("Role");
        role.setMaxLength(Person.ROLE_MAX_LENGTH);
        role.setPlaceholder("Optional");
        role.setHelperText("Use 'kid' for persons under 18");

        important = new Checkbox("Important");

        // Initialize buttons
        saveBtn = new Button("Save", event -> savePerson());
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        cancelBtn = new Button("Cancel", event -> clearForm());

        // Build form layout - single column
        var formLayout = new FormLayout();
        formLayout.add(firstName);
        formLayout.add(lastName);
        formLayout.add(email);
        formLayout.add(phone);
        formLayout.add(dateOfBirth);
        formLayout.add(occupation);
        formLayout.add(role);
        formLayout.add(important);
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1)
        );

        // Button layout at bottom
        var buttonLayout = new HorizontalLayout(saveBtn, cancelBtn);
        buttonLayout.addClassNames(LumoUtility.Gap.SMALL);

        // Configure main layout
        setSizeFull();
        addClassNames(
            LumoUtility.BoxSizing.BORDER,
            LumoUtility.Display.FLEX,
            LumoUtility.FlexDirection.COLUMN,
            LumoUtility.Padding.MEDIUM,
            LumoUtility.Gap.MEDIUM
        );

        add(new ViewToolbar("Person Form"));
        add(formLayout);
        add(buttonLayout);
    }

    private void savePerson() {
        try {
            // Validate required fields at UI level before service call
            if (!validateRequiredFields()) {
                return;
            }

            // Call service - this will trigger entity and business rule validation
            personService.createPerson(
                firstName.getValue().trim(),
                lastName.getValue().trim(),
                email.getValue().trim(),
                phone.getValue().trim(),
                dateOfBirth.getValue(),
                getOptionalValue(occupation),
                getOptionalValue(role),
                important.getValue()
            );

            // Success
            clearForm();
            Notification.show("Person saved successfully", 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (IllegalArgumentException e) {
            // Show validation error from entity or service
            Notification.show("Validation error: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } catch (Exception e) {
            // Show unexpected errors
            Notification.show("Error saving person: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private boolean validateRequiredFields() {
        if (firstName.isEmpty()) {
            showFieldError("First name is required");
            firstName.focus();
            return false;
        }
        if (lastName.isEmpty()) {
            showFieldError("Last name is required");
            lastName.focus();
            return false;
        }
        if (email.isEmpty()) {
            showFieldError("Email is required");
            email.focus();
            return false;
        }
        if (phone.isEmpty()) {
            showFieldError("Phone is required");
            phone.focus();
            return false;
        }
        if (dateOfBirth.isEmpty()) {
            showFieldError("Date of birth is required");
            dateOfBirth.focus();
            return false;
        }
        return true;
    }

    private void showFieldError(String message) {
        Notification.show(message, 3000, Notification.Position.MIDDLE)
            .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private String getOptionalValue(TextField field) {
        String value = field.getValue();
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }

    private void clearForm() {
        firstName.clear();
        lastName.clear();
        email.clear();
        phone.clear();
        dateOfBirth.clear();
        occupation.clear();
        role.clear();
        important.clear();
        firstName.focus();
    }
}
