package ch.notfallguide.controller;

import ch.notfallguide.LanguageSelector;
import ch.notfallguide.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controls the home page actions and language selection.
 */
public class HomePageController {

    private static final String HELP_ME_NODE_ID = "start.self";
    private static final String HELP_OTHER_NODE_ID = "start.other";

    @FXML private Label titleLabel;
    @FXML private Label heroEyebrowLabel;
    @FXML private Label heroTitleLabel;
    @FXML private Label heroTextLabel;
    @FXML private Label actionSubtitleLabel;
    @FXML private Label emergencyTitleLabel;
    @FXML private Label emergencyTextLabel;
    @FXML private Label poisonTitleLabel;
    @FXML private Label poisonTextLabel;
    @FXML private Button helpMeButton;
    @FXML private Button helpOtherButton;
    @FXML private MenuButton languageMenuButton;

    /**
     * Connects the home page controls after the FXML file has been loaded.
     */
    public void initialize() {
        configureHomeActionButtons();
        helpMeButton.setOnAction(event -> openGuidePage(HELP_ME_NODE_ID));
        helpOtherButton.setOnAction(event -> openGuidePage(HELP_OTHER_NODE_ID));
        addLanguageMenuButtonMenuItems();
    }

    private void configureHomeActionButtons() {
        helpMeButton.setMaxWidth(Double.MAX_VALUE);
        helpOtherButton.setMaxWidth(Double.MAX_VALUE);
        helpMeButton.setMinHeight(62);
        helpMeButton.setPrefHeight(62);
        helpOtherButton.setMinHeight(62);
        helpOtherButton.setPrefHeight(62);
        helpMeButton.getStyleClass().setAll("button", "home-action-button", "home-action-button-primary");
        helpOtherButton.getStyleClass().setAll("button", "home-action-button", "home-action-button-secondary");
    }

    private void addLanguageMenuButtonMenuItems() {
        languageMenuButton.getItems().clear();
        for (Locale locale : LanguageSelector.getSupportedLanguages()) {
            MenuItem languageMenuItem = new MenuItem();
            languageMenuItem.setText(locale.getDisplayLanguage(locale));
            languageMenuItem.setOnAction(mouseEvent -> switchLanguage(locale));
            languageMenuItem.getStyleClass().add("menu-button-item");
            languageMenuButton.getItems().add(languageMenuItem);
        }
    }

    /**
     * Switches the UI text to the selected language.
     *
     * @param locale selected locale
     */
    public void switchLanguage(Locale locale) {
        LanguageSelector.switchLocale(locale);
        updateTexts();
    }

    private void updateTexts() {
        ResourceBundle bundle = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());

        titleLabel.setText(bundle.getString("home.title"));
        heroEyebrowLabel.setText(bundle.getString("home.eyebrow"));
        heroTitleLabel.setText(bundle.getString("home.heroTitle"));
        heroTextLabel.setText(bundle.getString("home.heroText"));
        actionSubtitleLabel.setText(bundle.getString("home.actionSubtitle"));
        emergencyTitleLabel.setText(bundle.getString("home.emergencyTitle"));
        emergencyTextLabel.setText(bundle.getString("home.emergencyText"));
        poisonTitleLabel.setText(bundle.getString("home.poisonTitle"));
        poisonTextLabel.setText(bundle.getString("home.poisonText"));
        helpMeButton.setText(bundle.getString("home.helpMe"));
        helpOtherButton.setText(bundle.getString("home.helpOther"));
        languageMenuButton.setText(bundle.getString("home.language"));
    }

    private void openGuidePage(String nodeID) {
        SceneManager.switchToGuide(nodeID);
    }

}
