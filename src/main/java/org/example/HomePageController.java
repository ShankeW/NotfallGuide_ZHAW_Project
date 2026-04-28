package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.example.model.LanguageSelector;

import java.util.Locale;
import java.util.ResourceBundle;

public class HomePageController {

    private final LanguageSelector languageSelector = new LanguageSelector();

    @FXML
    private Label titleLabel;

    @FXML
    private Button helpMeButton;

    @FXML
    private Button helpOtherButton;

    public void switchToGerman() {
        languageSelector.switchLocale(Locale.GERMAN);
        updateTexts();
        System.out.println("Deutsch gewählt");
    }

    public void switchToEnglish() {
        languageSelector.switchLocale(Locale.ENGLISH);
        updateTexts();
        System.out.println("English selected");
    }

    private void updateTexts() {
        ResourceBundle bundle = ResourceBundle.getBundle("home", languageSelector.getCurrentLocale());

        titleLabel.setText(bundle.getString("home.title"));
        helpMeButton.setText(bundle.getString("home.helpMe"));
        helpOtherButton.setText(bundle.getString("home.helpOther"));
    }
}