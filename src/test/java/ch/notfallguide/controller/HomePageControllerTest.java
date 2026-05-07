package ch.notfallguide.controller;

import ch.notfallguide.LanguageSelector;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomePageControllerTest {

    private HomePageController controller;
    private Label titleLabel;
    private Label heroTitleLabel;
    private Button helpMeButton;
    private Button helpOtherButton;
    private Button languageButton;

    @BeforeAll
    static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX toolkit is already running.
        }
    }

    @BeforeEach
    void setUp() throws IllegalAccessException {
        LanguageSelector.switchLocale(Locale.GERMAN);
        controller = new HomePageController();
        titleLabel = new Label();
        heroTitleLabel = new Label();
        helpMeButton = new Button();
        helpOtherButton = new Button();
        languageButton = new Button("Sprache wählen");

        setField("titleLabel", titleLabel);
        setField("heroEyebrowLabel", new Label());
        setField("heroTitleLabel", heroTitleLabel);
        setField("heroTextLabel", new Label());
        setField("actionSubtitleLabel", new Label());
        setField("emergencyTitleLabel", new Label());
        setField("emergencyTextLabel", new Label());
        setField("poisonTitleLabel", new Label());
        setField("poisonTextLabel", new Label());
        setField("helpMeButton", helpMeButton);
        setField("helpOtherButton", helpOtherButton);
        setField("languageButton", languageButton);
    }

    @Test
    void hp01InitializeConfiguresHomeButtonsAndLanguageMenu() throws IllegalAccessException {
        controller.initialize();

        ContextMenu languageContextMenu = getLanguageContextMenu();
        assertEquals(2, languageContextMenu.getItems().size());
        assertTrue(helpMeButton.getStyleClass().contains("home-action-button-primary"));
        assertTrue(helpOtherButton.getStyleClass().contains("home-action-button-secondary"));
        assertTrue(languageButton.getStyleClass().contains("language-button")
                || languageButton.getStyleClass().contains("language-pill"));
    }

    @Test
    void hp02SwitchLanguageUpdatesHomeTexts() {
        controller.initialize();
        controller.switchLanguage(Locale.ENGLISH);

        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());
        assertEquals("What happened?", titleLabel.getText());
        assertEquals("Fast help in an emergency", heroTitleLabel.getText());
        assertEquals("I need help", helpMeButton.getText());
        assertEquals("Someone else needs help", helpOtherButton.getText());
        assertEquals("Change Language", languageButton.getText());
    }

    private void setField(String fieldName, Object value) throws IllegalAccessException {
        try {
            Field field = HomePageController.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(controller, value);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Missing test field: " + fieldName, e);
        }
    }

    private ContextMenu getLanguageContextMenu() throws IllegalAccessException {
        try {
            Field field = HomePageController.class.getDeclaredField("languageContextMenu");
            field.setAccessible(true);
            return (ContextMenu) field.get(controller);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Missing test field: languageContextMenu", e);
        }
    }
}
