package ch.notfallguide.IO;

import ch.notfallguide.AppConstants;
import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Objects;
import java.util.Optional;

/**
 * Creates Nodes based on a semicolon separated guide file.
 * File content follows the given rules:
 *  - Node; defines a Node that can be created. The second element must be a unique NodeID.
 *  - Title; defines text to be a Node title. The second element is the resource key.
 *  - Content; defines text to be added to a Node. All following elements are added to the content list.
 *  - Option; defines a GuideOption record. The second element is its content, the third a NodeID.
 *  - End; defines the end of a Node.
 */
public class FileNodeCreator implements NodeCreator {
    private final String filePath;

    /**
     * Creates a new FileNodeCreator.
     * @param filePath the path to the file that will be read.
     */
    public FileNodeCreator(String filePath) {
        this.filePath = Objects.requireNonNull(filePath, "File path must not be null");
    }

    /**
     * Creates a new Node based on the content of a given file.
     * @param nodeID Node ID used in Node creation.
     * @return a new Node based on the content of the file and Node ID.
     */
    @Override
    public Optional<Node> getNode(String nodeID) {
        if (nodeID == null || nodeID.isBlank()) {
            return Optional.empty();
        }

        try {
            Optional<BufferedReader> optionalReader = createReader();
            if (optionalReader.isEmpty()) {
                return Optional.empty();
            }

            try (BufferedReader reader = optionalReader.get()) {
                Optional<Integer> nodePosition = findNodePosition(nodeID);
                if (nodePosition.isEmpty()) {
                    return Optional.empty();
                }

                // Skip to the line after the requested Node marker.
                for (int i = 0; i <= nodePosition.get(); i++) {
                    reader.readLine();
                }

                return buildNode(reader, nodeID);
            }
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private Optional<Node> buildNode(BufferedReader reader, String nodeID) throws IOException {
        Node newNode = new Node(nodeID);
        String currentLine;

        while ((currentLine = reader.readLine()) != null) {
            String[] fields = getLineAsArray(currentLine);
            if (fields.length == 0) {
                return Optional.empty();
            }

            switch (fields[AppConstants.MARKER_INDEX]) {
                case AppConstants.TITLE_MARKER:
                    if (hasInvalidFieldCount(fields, AppConstants.TITLE_FIELD_COUNT)) {
                        return Optional.empty();
                    }
                    newNode.setTitle(fields[AppConstants.VALUE_INDEX]);
                    break;

                case AppConstants.CONTENT_MARKER:
                    if (fields.length < AppConstants.CONTENT_MIN_FIELD_COUNT) {
                        return Optional.empty();
                    }
                    for (int i = AppConstants.VALUE_INDEX; i < fields.length; i++) {
                        newNode.addContent(fields[i]);
                    }
                    break;

                case AppConstants.OPTION_MARKER:
                    if (hasInvalidFieldCount(fields, AppConstants.OPTION_FIELD_COUNT)) {
                        return Optional.empty();
                    }
                    GuideOption guideOption = new GuideOption(fields[AppConstants.VALUE_INDEX], fields[AppConstants.OPTION_TARGET_INDEX]);
                    newNode.addGuideOption(guideOption);
                    break;

                case AppConstants.END_MARKER:
                    if (hasInvalidFieldCount(fields, AppConstants.END_FIELD_COUNT)) {
                        return Optional.empty();
                    }
                    return nodeIsComplete(newNode) ? Optional.of(newNode) : Optional.empty();

                default:
                    return Optional.empty();
            }
        }

        return Optional.empty();
    }

    /**
     * Finds the line where the specified Node id can be found in the file.
     * @param nodeID the Node ID.
     * @return if found, returns the index of the Node; otherwise returns Optional.empty().
     * @throws IOException if file cannot be read by File Reader.
     */
    public Optional<Integer> findNodePosition(String nodeID) throws IOException {
        if (nodeID == null || nodeID.isBlank()) {
            return Optional.empty();
        }

        String currentLine;
        int currentPosition = 0;

        Optional<BufferedReader> optionalReader = createReader();
        if (optionalReader.isEmpty()) {
            return Optional.empty();
        }

        try (BufferedReader reader = optionalReader.get()) {
            while ((currentLine = reader.readLine()) != null) {
                String[] fields = getLineAsArray(currentLine);
                if (fields.length == AppConstants.NODE_FIELD_COUNT
                        && fields[AppConstants.MARKER_INDEX].equals(AppConstants.NODE_MARKER)
                        && fields[AppConstants.NODE_ID_INDEX].equals(nodeID)) {
                    return Optional.of(currentPosition);
                }
                currentPosition++;
            }
        }

        return Optional.empty();
    }

    private String[] getLineAsArray(String fileLine) {
        return fileLine.split(AppConstants.DELIMITER, 0);
    }

    private boolean hasInvalidFieldCount(String[] fields, int expectedFieldCount) {
        return fields.length != expectedFieldCount;
    }

    private boolean nodeIsComplete(Node node) {
        return node.getTitle() != null && !node.getContentList().isEmpty();
    }

    private Optional<BufferedReader> createReader() throws IOException {
        File file = new File(filePath);
        if (file.exists()) {
            return Optional.of(Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8));
        }

        InputStream resourceStream = FileNodeCreator.class.getClassLoader().getResourceAsStream(filePath);
        if (resourceStream == null) {
            return Optional.empty();
        }

        return Optional.of(new BufferedReader(new InputStreamReader(resourceStream, StandardCharsets.UTF_8)));
    }
}
