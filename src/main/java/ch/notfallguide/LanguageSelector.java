package ch.notfallguide;

import java.util.List;
import java.util.Locale;

/**
 * Verwaltet die aktuell ausgewählte Sprache der Anwendung.
 *
 * Diese Klasse ermöglicht das Wechseln zwischen unterstützten
 * Sprachen sowie das zyklische Durchschalten der verfügbaren Locales.
 */
public final class LanguageSelector {

    /**
     * Speichert die aktuell aktive Sprache.
     * Standardmässig ist Deutsch ausgewählt.
     */
    private static Locale currentLocale = Locale.GERMAN;

    /**
     * Liste aller unterstützten Sprachen.
     */
    private static final List<Locale> SUPPORTED_LOCALES = List.of(Locale.GERMAN, Locale.ENGLISH);

    /**
     * Verhindert Instanzen dieser Utility-Klasse.
     */
    private LanguageSelector() {
    }

    /**
     * Wechselt die aktuelle Sprache der Anwendung.
     *
     * Die Sprache wird nur geändert, wenn das übergebene Locale
     * unterstützt wird und nicht null ist.
     *
     * @param locale neues Locale der Anwendung
     */
    public static void switchLocale(Locale locale) {
        if (locale != null && SUPPORTED_LOCALES.contains(locale)) {
            currentLocale = locale;
        }
    }

    /**
     * Wechselt zur nächsten verfügbaren Sprache.
     *
     * Wenn das Ende der Liste erreicht wird,
     * beginnt die Auswahl wieder von vorne.
     */
    public static void cycleLocale() {
        int currentPosition = SUPPORTED_LOCALES.indexOf(currentLocale);
        currentPosition++;

        if (currentPosition >= SUPPORTED_LOCALES.size()) {
            currentPosition = 0;
        }

        switchLocale(SUPPORTED_LOCALES.get(currentPosition));
    }

    /**
     * Gibt alle unterstützten Sprachen zurück.
     *
     * @return unveränderbare Liste der unterstützten Locales
     */
    public static List<Locale> getSupportedLanguages() {
        return SUPPORTED_LOCALES;
    }

    /**
     * Gibt die aktuell aktive Sprache zurück.
     *
     * @return aktuelles Locale
     */
    public static Locale getCurrentLocale() {
        return currentLocale;
    }
}
