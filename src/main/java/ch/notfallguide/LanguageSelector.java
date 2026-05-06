package ch.notfallguide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Verwaltet die aktuell ausgewählte Sprache der Anwendung.
 *
 * Diese Klasse ermöglicht das Wechseln zwischen unterstützten
 * Sprachen sowie das zyklische Durchschalten der verfügbaren Locales.
 */
public class LanguageSelector {

    /**
     * Speichert die aktuell aktive Sprache.
     * Standardmässig ist Deutsch ausgewählt.
     */
    private static Locale currentLocale = Locale.GERMAN;

    /**
     * Liste aller unterstützten Sprachen.
     */
    private static final List<Locale> supportedLocales = new ArrayList<>(
            Arrays.asList(Locale.GERMAN, Locale.ENGLISH)
    );

    /**
     * Wechselt die aktuelle Sprache der Anwendung.
     *
     * Die Sprache wird nur geändert, wenn das übergebene Locale
     * unterstützt wird und nicht null ist.
     *
     * @param locale neues Locale der Anwendung
     */
    public static void switchLocale(Locale locale) {
        if (locale != null && supportedLocales.contains(locale)){
            currentLocale = locale;
        }
    }

    /**
     * Wechselt zur nächsten verfügbaren Sprache.
     *
     * Wenn das Ende der Liste erreicht wird,
     * beginnt die Auswahl wieder von vorne.
     */
    public static void cycleLocale(){
        int currentPosition = supportedLocales.indexOf(currentLocale);
        currentPosition++;

        if (currentPosition >= supportedLocales.size()){
            currentPosition = 0;
        }

        switchLocale(supportedLocales.get(currentPosition));
    }

    /**
     * Gibt alle unterstützten Sprachen zurück.
     *
     * @return Liste der unterstützten Locales
     */
    public static List<Locale> getSupportedLanguages(){
        return supportedLocales;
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