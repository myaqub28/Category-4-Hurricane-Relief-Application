package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.VictimProfile;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Handles the affected people and pets form. */
public class AffectedPeopleController {
    private final ReliefSystem reliefSystem = App.getReliefSystem();

    @FXML private VBox peopleContainer, petsContainer;
    @FXML private TextField firstNameField, lastNameField, ageField;
    @FXML private TextField petNameField, petTypeField;
    @FXML private CheckBox serviceAnimalCheck;

    public static final class Person {
        private final String firstName;
        private final String lastName;
        private final int age;

        public Person(String firstName, String lastName, int age) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
        }

        public String firstName() { return firstName; }
        public String lastName() { return lastName; }
        public int age() { return age; }
    }
    public static final class Pet {
        private final String name;
        private final String type;
        private final boolean serviceAnimal;

        public Pet(String name, String type, boolean serviceAnimal) {
            this.name = name;
            this.type = type;
            this.serviceAnimal = serviceAnimal;
        }

        public String name() { return name; }
        public String type() { return type; }
        public boolean serviceAnimal() { return serviceAnimal; }
    }
    private static final class PersonFields {
        private final TextField first;
        private final TextField last;
        private final TextField age;

        private PersonFields(TextField first, TextField last, TextField age) {
            this.first = first;
            this.last = last;
            this.age = age;
        }

        public TextField first() { return first; }
        public TextField last() { return last; }
        public TextField age() { return age; }
    }
    private static final class PetFields {
        private final TextField name;
        private final TextField type;
        private final CheckBox service;

        private PetFields(TextField name, TextField type, CheckBox service) {
            this.name = name;
            this.type = type;
            this.service = service;
        }

        public TextField name() { return name; }
        public TextField type() { return type; }
        public CheckBox service() { return service; }
    }
    private final List<PersonFields> people = new ArrayList<>();
    private final List<PetFields> pets = new ArrayList<>();
    // private static List<Person> draftPeople = List.of();
    // private static List<Pet> draftPets = List.of();

    // public static List<Person> getDraftPeople() { return draftPeople; }
    // public static List<Pet> getDraftPets() { return draftPets; }
    // public static void clearDraft() { draftPeople = List.of(); draftPets = List.of(); }

    @FXML private void initialize() {
        people.add(new PersonFields(firstNameField, lastNameField, ageField));
        pets.add(new PetFields(petNameField, petTypeField, serviceAnimalCheck));
    }

    private Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-prompt-text-fill: #666666; -fx-text-fill: #111111;");
        return field;
    }

    @FXML private void addPerson() {
        TextField first = field("First name"), last = field("Last name"), age = field("Age");
        Label title = label("Person " + (people.size() + 1));
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111111;");
        VBox card = new VBox(5, title, label("First Name *"), first,
                label("Last Name *"), last, label("Age *"), age);
        peopleContainer.getChildren().add(card);
        people.add(new PersonFields(first, last, age));
    }

    private HBox petRow(String text, TextField field) {
        Label label = new Label(text);
        label.setMinWidth(44);
        label.setStyle("-fx-text-fill: #111111;");
        HBox row = new HBox(8, label, field);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(field, Priority.ALWAYS);
        return row;
    }

    @FXML private void addPet() {
        TextField name = field(""), type = field("");
        CheckBox service = new CheckBox("Service Animal");
        service.setStyle("-fx-text-fill: #111111;");
        petsContainer.getChildren().add(new VBox(5, label("Pet " + (pets.size() + 1)),
                petRow("Name:", name), petRow("Type:", type), service));
        pets.add(new PetFields(name, type, service));
    }

    @FXML private void handleContinue() throws IOException {
        List<Person> enteredPeople = new ArrayList<>();
        List<Pet> enteredPets = new ArrayList<>();
        for (PersonFields fields : people) {
            String first = fields.first().getText().trim(), last = fields.last().getText().trim();
            int age;
            try { age = Integer.parseInt(fields.age().getText().trim()); }
            catch (NumberFormatException e) { warn("Enter a valid whole-number age for each person."); return; }
            if (first.isEmpty() || last.isEmpty() || age < 0) {
                warn("Enter a first name, last name, and nonnegative age for each person."); return;
            }
            enteredPeople.add(new Person(first, last, age));
        }
        for (PetFields fields : pets) {
            String name = fields.name().getText().trim(), type = fields.type().getText().trim();
            if (name.isEmpty() && type.isEmpty() && !fields.service().isSelected()) continue;
            if (name.isEmpty() || type.isEmpty()) { warn("Enter both a name and type for each pet."); return; }
            enteredPets.add(new Pet(name, type, fields.service().isSelected()));
        }
        // draftPeople = List.copyOf(enteredPeople);
        // draftPets = List.copyOf(enteredPets);
        //App.setRoot("reviewrequest");
        
        // Prepare the affected people and pets for the facade.
        List<VictimProfile> victims = new ArrayList<>();
        List<String> petNames = new ArrayList<>();
        List<String> petTypes = new ArrayList<>();
        List<Boolean> serviceAnimals = new ArrayList<>();

        for (Person person : enteredPeople) {
            victims.add(new VictimProfile(
                    person.firstName(),
                    person.lastName(),
                    person.age(),
                    false,
                    false
            ));
        }

        for (Pet pet : enteredPets) {
            petNames.add(pet.name());
            petTypes.add(pet.type());
            serviceAnimals.add(pet.serviceAnimal());
        }

        // Save the affected people and pets in the shared ReliefSystem.
        reliefSystem.setDraftAffectedPeople(
                victims,
                petNames,
                petTypes,
                serviceAnimals
        );

        App.setRoot("reviewrequest");
    }

    private void warn(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
    @FXML private void goBack() throws IOException { App.goBack(); }
    // @FXML private void goHome() throws IOException { clearDraft(); App.resetNavigation("victimdashboard"); }
    @FXML private void goHome() throws IOException { reliefSystem.clearDraftAffectedPeople(); App.resetNavigation("victimdashboard"); }
    // @FXML private void goRequests() { warn("My Relief Requests is not connected yet."); }
    @FXML private void goRequests() throws IOException { App.setRoot("myreliefrequests"); }
    @FXML private void goProfile() { warn("Victim Profile is not connected yet."); }
}
