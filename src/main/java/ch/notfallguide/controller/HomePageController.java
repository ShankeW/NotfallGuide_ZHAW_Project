package ch.notfallguide.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import ch.notfallguide.SceneManager;
import ch.notfallguide.LanguageSelector;

import java.util.Locale;
import java.util.ResourceBundle;

public class HomePageController {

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

    private final String helpMeNodeid = "Nodeid";
    private final String helpOtherNodeid = "Nodeid2";

    public void initialize() {
        configureHomeActionButtons();
        helpMeButton.setOnAction(event -> openGuidePage(helpMeNodeid));
        helpOtherButton.setOnAction(event -> openGuidePage(helpOtherNodeid));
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

    private void addLanguageMenuButtonMenuItems(){
        for (Locale locale : LanguageSelector.getSupportedLanguages()){
            MenuItem languageMenuItem = new MenuItem();
            languageMenuItem.setText(locale.getDisplayLanguage(locale));
            languageMenuItem.setOnAction(mouseEvent -> switchLanguage(locale));
            languageMenuItem.getStyleClass().add("menu-button-item");
            languageMenuButton.getItems().add(languageMenuItem);
        }
    }

    public void switchLanguage(Locale locale){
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

    private void openGuidePage(String nodeID){
        SceneManager.switchToGuide(nodeID);
    }

}
