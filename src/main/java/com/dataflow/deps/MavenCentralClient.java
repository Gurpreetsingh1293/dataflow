package com.dataflow.deps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * MavenCentralClient handles talking to the official Maven Central Search API.
 * It asks the API: "Hey, what is the latest stable version of this library?"
 */
public class MavenCentralClient {

    /**
     * Default constructor.
     */
    public MavenCentralClient() {}

    // We reuse the same HttpClient for performance so we don't open/close connections constantly
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    
    // We already have Jackson from our V1/V2 days, so we'll use it to parse the API's JSON response!
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reaches out to the internet to find the latest version of a dependency.
     * Returns null if it can't find anything or if there's a network issue.
     */
    public static String getLatestVersion(String groupId, String artifactId) {
        try {
            // 1. Build the search query exactly how the Maven API expects it (g:groupId AND a:artifactId)
            String query = "g:" + groupId + " AND a:" + artifactId;
            // URLs can't have spaces, so we must encode the query!
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());

            // 2. Build the full URL. We only ask for 1 row (rows=1) because we only need the top result.
            String url = "https://search.maven.org/solrsearch/select?q=" + encodedQuery + "&rows=1&wt=json";

            // 3. Prepare our HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            // 4. Send the request and wait for the response as a simple String
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // 5. Parse the JSON string into a tree structure so we can grab exactly what we need
                JsonNode rootNode = mapper.readTree(response.body());
                JsonNode docsArray = rootNode.path("response").path("docs");

                // If the array has at least one result, grab the "latestVersion" field from the first item
                if (docsArray.isArray() && !docsArray.isEmpty()) {
                    return docsArray.get(0).path("latestVersion").asText();
                }
            }
        } catch (Exception e) {
            // TODO: In a bigger app, we might want to log this properly, but for now we just swallow the error
            // and return null so the checker knows we couldn't find an update.
        }

        return null;
    }
}
