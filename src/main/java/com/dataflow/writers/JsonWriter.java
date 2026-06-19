package com.dataflow.writers;

import com.dataflow.core.DataTable;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;

/**
 * JsonWriter saves a DataTable back to a JSON file.
 */
public class JsonWriter {

    /**
     * Default constructor.
     */
    public JsonWriter() {}

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        // This is a great trick: it tells Jackson to "pretty print" the JSON.
        // That means it will be nicely indented and easy for a human to read!
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * export method.
     * @param table parameter
     * @param filePath parameter
     * @throws IOException if an error occurs
     */
    public static void export(DataTable table, String filePath) throws IOException {
        // Jackson is incredibly smart. We just give it the File path and our List of Maps.
        // It does all the heavy lifting of turning it into a JSON array instantly.
        mapper.writeValue(new File(filePath), table.getRows());
    }
}
