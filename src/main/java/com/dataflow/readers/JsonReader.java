package com.dataflow.readers;

import com.dataflow.core.DataTable;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JsonReader is responsible for reading a JSON file and converting it into our DataTable.
 */
public class JsonReader {

    /**
     * Default constructor.
     */
    public JsonReader() {}

    // Jackson's main tool for reading and writing JSON is the ObjectMapper
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads a JSON file that contains an array of objects.
     * Example format expected: [{"Name": "Alice", "Age": "30"}, {"Name": "Bob", "Age": "25"}]
     */
    public static DataTable read(String filePath) throws IOException {
        // 1. Tell Jackson to read the file into a List of Maps.
        // The TypeReference is a little Jackson trick that tells it exactly what Java types to expect.
        List<Map<String, String>> rows = mapper.readValue(
            new File(filePath), 
            new TypeReference<List<Map<String, String>>>() {}
        );

        // If the file was an empty array [], return an empty table so we don't crash later
        if (rows == null || rows.isEmpty()) {
            return new DataTable(new ArrayList<>(), new ArrayList<>());
        }

        // 2. We need headers for our DataTable.
        // JSON doesn't have a separate "header" row like CSV does. 
        // So we will just grab the keys from the very first row and use them as our official headers.
        Map<String, String> firstRow = rows.get(0);
        List<String> headers = new ArrayList<>(firstRow.keySet());

        // 3. Return the populated DataTable!
        return new DataTable(headers, rows);
    }
}
