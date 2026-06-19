package com.dataflow.deps;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * PomUpdater handles modifying the pom.xml with new dependency versions.
 * Instead of using an XML parser to write the file (which often ruins comments and indentation),
 * we use a simple string matching approach to preserve the user's exact formatting!
 */
public class PomUpdater {

    /**
     * Default constructor.
     */
    public PomUpdater() {}

    /**
     * Replaces the versions of any outdated dependencies directly in the pom.xml file.
     */
    public static void updateVersions(String pomPath, List<Dependency> dependenciesWithUpdates) throws Exception {
        Path path = Path.of(pomPath);
        
        // 1. Read the entire file line by line into memory
        List<String> lines = Files.readAllLines(path);
        
        // 2. We loop over every dependency that actually needs an update
        for (Dependency dep : dependenciesWithUpdates) {
            
            // We search for the artifactId to locate the exact dependency block
            String searchString = "<artifactId>" + dep.artifactId() + "</artifactId>";
            
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(searchString)) {
                    // We found the artifact! Now we look at the next few lines to find its <version> tag.
                    // Usually, <version> is right below <artifactId>, so checking the next 3 lines is very safe.
                    for (int j = i + 1; j <= i + 3 && j < lines.size(); j++) {
                        String line = lines.get(j);
                        
                        // If this line contains the old version, we replace it with the new version!
                        if (line.contains("<version>") && line.contains(dep.currentVersion())) {
                            lines.set(j, line.replace(dep.currentVersion(), dep.latestVersion()));
                            break; // Stop looking ahead, we fixed it!
                        }
                    }
                    break; // Stop searching for this artifact in the rest of the file
                }
            }
        }
        
        // 3. Write the modified lines back to the exact same file
        Files.write(path, lines);
    }
}
