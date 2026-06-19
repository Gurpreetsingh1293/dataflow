package com.dataflow.writers;

import com.dataflow.core.DataTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CsvWriter saves a DataTable back to a CSV file.
 */
public class CsvWriter {

    /**
     * Default constructor.
     */
    public CsvWriter() {}
    
    /**
     * export method.
     * @param table parameter
     * @param filePath parameter
     * @throws IOException if an error occurs
     */
    public static void export(DataTable table, String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        List<String> headers = table.getHeaders();
        
        // 1. Build and write the very first line (our headers separated by commas)
        lines.add(String.join(",", headers));
        
        // 2. Loop through our data and build the remaining lines
        for (Map<String, String> row : table.getRows()) {
            List<String> values = new ArrayList<>();
            
            // We use the headers list to ensure the values stay in the exact same order!
            for (String header : headers) {
                // If a value is missing, we just put an empty string
                String val = row.getOrDefault(header, "");
                values.add(val);
            }
            
            // Join the values with commas and add to our list
            lines.add(String.join(",", values));
        }
        
        // 3. Let Java handle actually writing all those lines to the disk
        Files.write(Path.of(filePath), lines);
    }
}
