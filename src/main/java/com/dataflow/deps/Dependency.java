package com.dataflow.deps;

/**
 * A simple container to hold the details of a dependency we find in the pom.xml.
 * Using a Java Record here because it automatically gives us getters, equals(), and toString(),
 * which keeps our code super clean and readable!
 */
public record Dependency(String groupId, String artifactId, String currentVersion, String latestVersion) {

    /**
     * Helper method to easily create a copy of this dependency but with a new latest version attached.
     * Records are immutable (can't be changed after creation), so we return a new one!
     */
    public Dependency withLatestVersion(String newLatestVersion) {
        return new Dependency(this.groupId, this.artifactId, this.currentVersion, newLatestVersion);
    }
    
    /**
     * Checks if there's a newer version available compared to what we currently have.
     */
    public boolean hasUpdate() {
        if (latestVersion == null || latestVersion.isEmpty()) {
            return false;
        }
        return !currentVersion.equals(latestVersion);
    }
}
