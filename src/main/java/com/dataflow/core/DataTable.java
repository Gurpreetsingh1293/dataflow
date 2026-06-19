package com.dataflow.core;

import com.dataflow.writers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DataTable represents our data in memory.
 * No matter what file format we read, it gets converted into this object.
 */
public class DataTable {
    
    // We keep track of the headers so we know the order of columns.
    // This is very important when saving back to CSV!
    private final List<String> headers;
    
    // Each row is just a map of Column Name -> Value.
    // For example: {"Name": "Alice", "Age": "30"}
    private final List<Map<String, String>> rows;

    /**
     * DataTable method.
     * @param headers parameter
     * @param rows parameter
     */
    public DataTable(List<String> headers, List<Map<String, String>> rows) {
        // We create new lists here to make sure no outside code 
        // can accidentally mess up our data after we create the table.
        this.headers = new ArrayList<>(headers);
        this.rows = new ArrayList<>(rows);
    }

    /**
     * getHeaders method.
     * @return result
     */
    public List<String> getHeaders() {
        return headers;
    }

    public List<Map<String, String>> getRows() {
        return rows;
    }

    /**
     * exportTo() saves the final data to a file.
     */
    public void exportTo(String format, String filePath) throws Exception {
        if ("csv".equalsIgnoreCase(format)) {
            CsvWriter.export(this, filePath);
        } else if ("json".equalsIgnoreCase(format)) {
            JsonWriter.export(this, filePath);
        } else if ("xlsx".equalsIgnoreCase(format) || "excel".equalsIgnoreCase(format)) {
            ExcelWriter.export(this, filePath);
        } else if ("pdf".equalsIgnoreCase(format)) {
            PdfWriter.export(this, filePath);
        } else {
            throw new IllegalArgumentException("Unknown format: " + format);
        }
    }
}
