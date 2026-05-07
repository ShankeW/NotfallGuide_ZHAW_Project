package ch.notfallguide;

/**
 * This class stores the static constants that can be used in any other classes.
 * Thereby, the appearances of magic numbers are avoided.
 */
public final class AppConstants {
    /**
     * Width of the mobile-sized application window.
     */
    public static final double APP_WIDTH = 430;

    /**
     * Height of the mobile-sized application window.
     */
    public static final double APP_HEIGHT = 760;

    /**
     * The file containing all information for creating a page
     */
    public static final String NODE_FILE_PATH = "nodes.csv";

    /**
     * This is the sign is used as a separator to separate elements in the file nodes.csv.
     */
    public static final String DELIMITER = ";";

    /**
     * A marker that is used to parse the information from nodes.csv file.
     */
    public static final String NODE_MARKER = "Node";

    /**
     * A marker that is used to parse the information from nodes.csv file.
     */
    public static final String TITLE_MARKER = "Title";

    /**
     * A marker that is used to parse the information from nodes.csv file.
     */
    public static final String CONTENT_MARKER = "Content";

    /**
     * A marker that is used to parse the information from nodes.csv file.
     */
    public static final String OPTION_MARKER = "Option";

    /**
     * A marker that is used to parse the information from nodes.csv file.
     */
    public static final String END_MARKER = "End";

    /**
     * An integer mapping to the index, where the marker is located in one file line.
     */
    public static final int MARKER_INDEX = 0;

    /**
     * An integer mapping to the index, where the NodeID is located in one file line.
     */
    public static final int NODE_ID_INDEX = 1;

    /**
     * An integer, that indicates the start index of the first value in the corresponding file line.
     */
    public static final int VALUE_INDEX = 1;

    /**
     * An integer that indicates the index of the target value/nodeID in the corresponding file line.
     */
    public static final int OPTION_TARGET_INDEX = 2;

    /**
     * An integer that indicates the number of string infos needed in one file line for creating a node.
     */
    public static final int NODE_FIELD_COUNT = 2;

    /**
     * An integer that indicates the number of string infos needed in one file line for setting the title for the node.
     */
    public static final int TITLE_FIELD_COUNT = 2;

    /**
     * Minimum number of elements required in the content list.
     */
    public static final int CONTENT_MIN_FIELD_COUNT = 2;

    /**
     * An integer that indicates the number of string infos needed in one file line for setting the option data for the node.
     */
    public static final int OPTION_FIELD_COUNT = 3;

    /**
     * An integer that indicates the number of string infos needed in one file line for the END marker.
     */
    public static final int END_FIELD_COUNT = 1;

    /**
     * This class creates no instances.
     */
    private AppConstants() {
    }
}
