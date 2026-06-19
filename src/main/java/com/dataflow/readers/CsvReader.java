package com.dataflow.readers;

import com.dataflow.core.DataTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CsvReader is responsible for reading a CSV file and turning it into our DataTable.
 */
public class CsvReader {

    /**
     * Default constructor.
     */
    public CsvReader() {}

    /**
     * Reads the given CSV file.
     * We keep this simple: we assume comma-separated values 
     * and we assume the very first line contains the headers.
     */
    public static DataTable read(String filePath) throws IOException {
        // 1. Read all lines from the file at once using standard Java NIO.
        List<String> lines = Files.readAllLines(Path.of(filePath));

        // If the file is empty, we just return an empty table to avoid crashing.
        if (lines.isEmpty()) {
            return new DataTable(new ArrayList<>(), new ArrayList<>());
        }

        // 2. The first line is our headers. We split it by comma.
        String headerLine = lines.get(0);
        String[] headerArray = headerLine.split(",");
        List<String> headers = List.of(headerArray);

        // 3. The rest of the lines are our data rows.
        List<Map<String, String>> rows = new ArrayList<>();
        
        // Notice we start the loop at index 1 to skip the header line!
        for (int i = 1; i < lines.size(); i++) {
            String rowLine = lines.get(i);
            
            // Skip empty lines just in case
            if (rowLine.trim().isEmpty()) {
                continue;
            }

            String[] values = rowLine.split(",");
            Map<String, String> rowMap = new HashMap<>();
            
            // Match each value to its corresponding header column
            for (int j = 0; j < headers.size(); j++) {
                // We use j < values.length to prevent errors if a row is mysteriously missing a column
                String value = (j < values.length) ? values[j] : "";
                rowMap.put(headers.get(j), value);
            }
            
            rows.add(rowMap);
        }

        // 4. Return our neatly packed DataTable!
        return new DataTable(headers, rows);
    }
}
