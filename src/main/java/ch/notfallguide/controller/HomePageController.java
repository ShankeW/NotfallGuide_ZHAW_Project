package ch.notfallguide.controller;

import ch.notfallguide.LanguageSelector;
import ch.notfallguide.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.List;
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
    @FXML private Button languageButton;
    @FXML private ScrollPane homeScrollPane;

    private Label languageButtonTextLabel;
    private ContextMenu languageContextMenu;

    /**
     * Creates a controller instance for JavaFX FXML loading.
     */
    public HomePageController() {
    }

    /**
     * Connects the home page controls after the FXML file has been loaded.
     */
    public void initialize() {
        configureTextSpacing();
        configureHomeActionButtons();
        configureLanguageButton();
        helpMeButton.setOnAction(event -> openGuidePage(HELP_ME_NODE_ID));
        helpOtherButton.setOnAction(event -> openGuidePage(HELP_OTHER_NODE_ID));
        addLanguageMenuItems();
        Platform.runLater(this::resetScrollPosition);
    }

    private void configureTextSpacing() {
        List.of(
                titleLabel,
                heroEyebrowLabel,
                heroTitleLabel,
                heroTextLabel,
                actionSubtitleLabel,
                emergencyTitleLabel,
                emergencyTextLabel,
                poisonTitleLabel,
                poisonTextLabel
        ).forEach(label -> label.setLineSpacing(4));
    }

    private void configureHomeActionButtons() {
        helpMeButton.setMaxWidth(Double.MAX_VALUE);
        helpOtherButton.setMaxWidth(Double.MAX_VALUE);
        helpMeButton.setMinHeight(64);
        helpMeButton.setPrefHeight(64);
        helpOtherButton.setMinHeight(64);
        helpOtherButton.setPrefHeight(64);
        helpMeButton.setFocusTraversable(false);
        helpOtherButton.setFocusTraversable(false);
        helpMeButton.getStyleClass().setAll("button", "home-action-button", "home-action-button-primary");
        helpOtherButton.getStyleClass().setAll("button", "home-action-button", "home-action-button-secondary");
    }

    private void configureLanguageButton() {
        languageContextMenu = new ContextMenu();
        languageContextMenu.getStyleClass().add("language-menu");
        languageContextMenu.setAutoHide(true);

        if (!languageButton.getStyleClass().contains("language-pill")) {
            languageButton.getStyleClass().add("language-pill");
        }
        if (!languageButton.getStyleClass().contains("language-button")) {
            languageButton.getStyleClass().add("language-button");
        }

        String initialText = languageButton.getText();
        languageButtonTextLabel = new Label(initialText);
        languageButtonTextLabel.getStyleClass().add("language-button-text");

        Label chevron = new Label("▾");
        chevron.getStyleClass().add("language-button-chevron");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonContent = new HBox(8, languageButtonTextLabel, spacer, chevron);
        buttonContent.setAlignment(Pos.CENTER_LEFT);
        buttonContent.getStyleClass().add("language-button-content");
        buttonContent.setMinWidth(130);
        buttonContent.setPrefWidth(130);
        buttonContent.setMaxWidth(Double.MAX_VALUE);

        languageButton.setGraphic(buttonContent);
        languageButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        languageButton.setFocusTraversable(false);
        languageButton.setMinWidth(160);
        languageButton.setPrefWidth(160);
        languageButton.setMinHeight(54);
        languageButton.setPrefHeight(54);
        languageButton.setOnAction(event -> toggleLanguageMenu());
    }

    private void resetScrollPosition() {
        if (homeScrollPane != null) {
            homeScrollPane.setVvalue(0);
        }
    }

    private void toggleLanguageMenu() {
        if (languageContextMenu.isShowing()) {
            languageContextMenu.hide();
            return;
        }
        languageContextMenu.show(languageButton, Side.BOTTOM, 0, 8);
    }

    private void addLanguageMenuItems() {
        languageContextMenu.getItems().clear();
        for (Locale locale : LanguageSelector.getSupportedLanguages()) {
            MenuItem languageMenuItem = new MenuItem(locale.getDisplayLanguage(locale));
            languageMenuItem.setOnAction(mouseEvent -> switchLanguage(locale));
            languageMenuItem.getStyleClass().add("menu-button-item");
            languageContextMenu.getItems().add(languageMenuItem);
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
        String languageText = bundle.getString("home.language");
        languageButton.setText(languageText);
        if (languageButtonTextLabel != null) {
            languageButtonTextLabel.setText(languageText);
        }
    }

    private void openGuidePage(String nodeID) {
        SceneManager.switchToGuide(nodeID);
    }

}
