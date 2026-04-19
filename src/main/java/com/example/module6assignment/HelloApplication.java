package com.example.module6assignment;

import javafx.application.Application;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        primaryStage.setTitle("Student Registration Form");
        primaryStage.setScene(createRegistrationScene());
        primaryStage.show();
    }

    private Scene createRegistrationScene() {
        Label heading = new Label("Registration Form");
        heading.getStyleClass().add("form-title");

        Label subheading = new Label("Enter your information. Each field is validated when you move to the next one.");
        subheading.getStyleClass().add("form-subtitle");

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField emailField = new TextField();
        TextField dateOfBirthField = new TextField();
        TextField zipCodeField = new TextField();

        firstNameField.setPromptText("2 to 25 characters");
        lastNameField.setPromptText("2 to 25 characters");
        emailField.setPromptText("name@farmingdale.edu");
        dateOfBirthField.setPromptText("MM/DD/YYYY");
        zipCodeField.setPromptText("5-digit zip code");

        Label firstNameStatus = createStatusLabel();
        Label lastNameStatus = createStatusLabel();
        Label emailStatus = createStatusLabel();
        Label dobStatus = createStatusLabel();
        Label zipStatus = createStatusLabel();

        BooleanProperty firstNameValid = new SimpleBooleanProperty(false);
        BooleanProperty lastNameValid = new SimpleBooleanProperty(false);
        BooleanProperty emailValid = new SimpleBooleanProperty(false);
        BooleanProperty dobValid = new SimpleBooleanProperty(false);
        BooleanProperty zipValid = new SimpleBooleanProperty(false);

        addValidation(firstNameField, firstNameStatus, firstNameValid,
                "Use 2 to 25 letters, spaces, apostrophes, or hyphens.",
                RegistrationValidator::isValidName);
        addValidation(lastNameField, lastNameStatus, lastNameValid,
                "Use 2 to 25 letters, spaces, apostrophes, or hyphens.",
                RegistrationValidator::isValidName);
        addValidation(emailField, emailStatus, emailValid,
                "Use a Farmingdale email ending in @farmingdale.edu.",
                RegistrationValidator::isValidFarmingdaleEmail);
        addValidation(dateOfBirthField, dobStatus, dobValid,
                "Use the MM/DD/YYYY format.",
                RegistrationValidator::isValidDateOfBirth);
        addValidation(zipCodeField, zipStatus, zipValid,
                "Use exactly 5 numeric digits.",
                RegistrationValidator::isValidZipCode);

        GridPane formGrid = new GridPane();
        formGrid.getStyleClass().add("form-grid");
        formGrid.setHgap(14);
        formGrid.setVgap(14);

        addRow(formGrid, 0, "First Name", firstNameField, firstNameStatus);
        addRow(formGrid, 1, "Last Name", lastNameField, lastNameStatus);
        addRow(formGrid, 2, "Email", emailField, emailStatus);
        addRow(formGrid, 3, "Date of Birth", dateOfBirthField, dobStatus);
        addRow(formGrid, 4, "Zip Code", zipCodeField, zipStatus);

        Button addButton = new Button("Add");
        addButton.getStyleClass().add("primary-button");
        addButton.disableProperty().bind(
                firstNameValid.not()
                        .or(lastNameValid.not())
                        .or(emailValid.not())
                        .or(dobValid.not())
                        .or(zipValid.not())
        );
        addButton.setOnAction(event -> stage.setScene(createSuccessScene(
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                emailField.getText().trim()
        )));

        Label helperText = new Label("The Add button remains disabled until every field is valid.");
        helperText.getStyleClass().add("helper-text");

        HBox buttonRow = new HBox(addButton);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(16, heading, subheading, formGrid, helperText, buttonRow);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(28));

        BorderPane root = new BorderPane(card);
        root.getStyleClass().add("app-background");
        BorderPane.setAlignment(card, Pos.CENTER);
        BorderPane.setMargin(card, new Insets(30));

        Scene scene = new Scene(root, 760, 520);
        scene.getStylesheets().add(getClass().getResource("/com/example/module6assignment/styles.css").toExternalForm());
        return scene;
    }

    private Scene createSuccessScene(String firstName, String lastName, String email) {
        Label title = new Label("Registration Complete");
        title.getStyleClass().add("form-title");

        Label message = new Label("The student record was added successfully.");
        message.getStyleClass().add("form-subtitle");

        Label summary = new Label(firstName + " " + lastName + "\n" + email);
        summary.getStyleClass().add("summary-label");

        Button backButton = new Button("Create Another");
        backButton.getStyleClass().add("primary-button");
        backButton.setOnAction(event -> stage.setScene(createRegistrationScene()));

        VBox layout = new VBox(18, title, message, summary, backButton);
        layout.getStyleClass().add("success-card");
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(36));

        BorderPane root = new BorderPane(layout);
        root.getStyleClass().add("app-background");
        BorderPane.setMargin(layout, new Insets(40));

        Scene scene = new Scene(root, 760, 520);
        scene.getStylesheets().add(getClass().getResource("/com/example/module6assignment/styles.css").toExternalForm());
        return scene;
    }

    private void addRow(GridPane gridPane, int rowIndex, String labelText, TextField textField, Label statusLabel) {
        Label fieldLabel = new Label(labelText);
        fieldLabel.getStyleClass().add("field-label");

        VBox inputBox = new VBox(6, textField, statusLabel);
        gridPane.add(fieldLabel, 0, rowIndex);
        gridPane.add(inputBox, 1, rowIndex);
    }

    private Label createStatusLabel() {
        Label statusLabel = new Label("Waiting for input");
        statusLabel.getStyleClass().add("status-pending");
        return statusLabel;
    }

    private void addValidation(TextField field,
                               Label statusLabel,
                               BooleanProperty validityFlag,
                               String invalidMessage,
                               FieldValidator validator) {
        // Validate when the user leaves the current field, matching the assignment requirement.
        field.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                boolean isValid = validator.isValid(field.getText().trim());
                validityFlag.set(isValid);
                updateValidationState(field, statusLabel, isValid, invalidMessage);
            }
        });

        // Keep button state and feedback in sync after the first validation attempt.
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!"Waiting for input".equals(statusLabel.getText())) {
                boolean isValid = validator.isValid(newValue.trim());
                validityFlag.set(isValid);
                updateValidationState(field, statusLabel, isValid, invalidMessage);
            }
        });
    }

    /**
     * Updates the visible validation state for a text field.
     *
     * @param field the text field being validated
     * @param statusLabel the label that displays the validation result
     * @param valid true when the text matches the required input rules
     * @param invalidMessage the message shown when validation fails
     */
    private void updateValidationState(TextField field, Label statusLabel, boolean valid, String invalidMessage) {
        if (valid) {
            statusLabel.setText("Valid input");
            statusLabel.setTextFill(Color.web("#1f7a46"));
            field.setStyle("-fx-border-color: #1f7a46; -fx-border-width: 1.4;");
        } else {
            statusLabel.setText(invalidMessage);
            statusLabel.setTextFill(Color.web("#b42318"));
            field.setStyle("-fx-border-color: #b42318; -fx-border-width: 1.4;");
        }
    }
}
