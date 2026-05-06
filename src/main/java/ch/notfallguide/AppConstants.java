package ch.notfallguide;

/**
 * Central constants used by the application.
 */
public final class AppConstants {
    public static final String NODE_FILE_PATH = "nodes.csv";
    public static final String DELIMITER = ";";
    public static final String NODE_MARKER = "Node";
    public static final String TITLE_MARKER = "Title";
    public static final String CONTENT_MARKER = "Content";
    public static final String OPTION_MARKER = "Option";
    public static final String END_MARKER = "End";
    public static final int MARKER_INDEX = 0;
    public static final int NODE_ID_INDEX = 1;
    public static final int VALUE_INDEX = 1;
    public static final int OPTION_TARGET_INDEX = 2;
    public static final int NODE_FIELD_COUNT = 2;
    public static final int TITLE_FIELD_COUNT = 2;
    public static final int CONTENT_MIN_FIELD_COUNT = 2;
    public static final int OPTION_FIELD_COUNT = 3;
    public static final int END_FIELD_COUNT = 1;

    private AppConstants() {
    }
}
