package com.dataflow.deps;

import java.util.ArrayList;
import java.util.List;

/**
 * DependencyChecker is the brain of the V3 update. 
 * It coordinates the PomParser, MavenCentralClient, and PomUpdater to execute the full check-and-update flow.
 */
public class DependencyChecker {

    /**
     * Default constructor.
     */
    public DependencyChecker() {}

    /**
     * Runs the dependency check process. 
     * If autoUpdate is true, it also modifies the file automatically!
     */
    public static void run(String pomPath, boolean autoUpdate) throws Exception {
        System.out.println("Checking dependencies...\n");

        // 1. Read the pom.xml to get the list of dependencies
        List<Dependency> currentDeps = PomParser.extractDependencies(pomPath);
        
        List<Dependency> checkedDeps = new ArrayList<>();
        int updatesAvailable = 0;

        // 2. Loop through each dependency and check Maven Central
        for (Dependency dep : currentDeps) {
            String latest = MavenCentralClient.getLatestVersion(dep.groupId(), dep.artifactId());
            
            // If the API returned a result, we create a new Dependency record with the latest version attached
            if (latest != null) {
                Dependency checkedDep = dep.withLatestVersion(latest);
                checkedDeps.add(checkedDep);
                
                // Keep track of how many actually need updating
                if (checkedDep.hasUpdate()) {
                    updatesAvailable++;
                }
            } else {
                // If we couldn't find it, we warn the user but keep going
                System.out.printf("%-15s %-7s %s%n", dep.artifactId(), dep.currentVersion(), "⚠ could not find on Maven Central");
            }
        }

        // 3. Print the clean terminal report
        for (Dependency dep : checkedDeps) {
            String status = dep.hasUpdate() ? "⚠ update available" : "✅ up to date";
            
            // System.out.printf is fantastic for aligning columns nicely in the terminal!
            // %-14s means "print a String, but pad it with spaces to be exactly 14 characters wide"
            System.out.printf("%-14s %-7s →  %-7s %s%n", 
                    dep.artifactId(), dep.currentVersion(), dep.latestVersion(), status);
        }

        System.out.println("\n" + updatesAvailable + " updates available out of " + checkedDeps.size() + " dependencies checked.");

        // 4. If the user passed --auto-update and we actually have updates to do, we call PomUpdater!
        if (autoUpdate && updatesAvailable > 0) {
            System.out.println("\nAuto-updating pom.xml...");
            
            // Filter our list to ONLY include the ones that need updates
            List<Dependency> toUpdate = new ArrayList<>();
            for (Dependency dep : checkedDeps) {
                if (dep.hasUpdate()) {
                    toUpdate.add(dep);
                }
            }
            
            PomUpdater.updateVersions(pomPath, toUpdate);
            System.out.println("pom.xml updated successfully");
        }
    }
}
