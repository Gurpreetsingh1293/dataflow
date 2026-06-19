package com.dataflow.deps;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * PomParser safely reads the pom.xml file to find what libraries our project depends on.
 * We use standard Java XML tools (DOM parsing) so we don't have to write messy regexes to find tags.
 */
public class PomParser {

    /**
     * Default constructor.
     */
    public PomParser() {}

    /**
     * Reads the provided pom.xml file and returns a list of Dependency objects.
     */
    public static List<Dependency> extractDependencies(String pomPath) throws Exception {
        List<Dependency> dependencies = new ArrayList<>();

        // 1. Setup the standard Java XML parser
        File pomFile = new File(pomPath);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        // 2. Parse the file into a "Document" tree in memory
        Document document = builder.parse(pomFile);
        document.getDocumentElement().normalize(); // Cleans up weird text spacing

        // 3. Find every single <dependency> block in the entire file
        NodeList dependencyNodes = document.getElementsByTagName("dependency");

        // 4. Loop through them and extract the details
        for (int i = 0; i < dependencyNodes.getLength(); i++) {
            Node node = dependencyNodes.item(i);

            // We only care about actual XML elements, not text nodes or comments
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                // Grab the text inside <groupId>, <artifactId>, and <version>
                String groupId = getTagValue("groupId", element);
                String artifactId = getTagValue("artifactId", element);
                String version = getTagValue("version", element);

                // Sometimes dependencies are managed by a parent POM and don't have an explicit version here.
                // For simplicity in V3, we will only check dependencies that explicitly state their version!
                if (groupId != null && artifactId != null && version != null && !version.isEmpty()) {
                    dependencies.add(new Dependency(groupId, artifactId, version, null));
                }
            }
        }

        return dependencies;
    }

    /**
     * Helper method to safely extract text from a specific XML tag.
     */
    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag);
        if (nodeList != null && nodeList.getLength() > 0) {
            Node node = nodeList.item(0);
            if (node != null && node.getTextContent() != null) {
                return node.getTextContent().trim();
            }
        }
        return null;
    }
}
