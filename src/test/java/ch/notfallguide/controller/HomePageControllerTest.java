package ch.notfallguide.controller;

import ch.notfallguide.LanguageSelector;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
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
    private MenuButton languageMenuButton;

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
        languageMenuButton = new MenuButton();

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
        setField("languageMenuButton", languageMenuButton);
    }

    @Test
    void hp01InitializeConfiguresHomeButtonsAndLanguageMenu() {
        controller.initialize();

        assertEquals(2, languageMenuButton.getItems().size());
        assertTrue(helpMeButton.getStyleClass().contains("home-action-button-primary"));
        assertTrue(helpOtherButton.getStyleClass().contains("home-action-button-secondary"));
    }

    @Test
    void hp02SwitchLanguageUpdatesHomeTexts() {
        controller.switchLanguage(Locale.ENGLISH);

        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());
        assertEquals("What happened?", titleLabel.getText());
        assertEquals("Fast help in an emergency", heroTitleLabel.getText());
        assertEquals("I need help", helpMeButton.getText());
        assertEquals("Someone else needs help", helpOtherButton.getText());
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
}
