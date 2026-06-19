package com.dataflow.readers;

import com.dataflow.core.DataTable;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PdfReader uses Apache PDFBox to extract text from a PDF.
 * Reading tables from PDFs is notoriously difficult because PDFs only store visual coordinates, not structures.
 * We use a simple trick: we read line-by-line and assume columns are separated by spaces.
 */
public class PdfReader {

    /**
     * Default constructor.
     */
    public PdfReader() {}

    /**
     * read method.
     * @param filePath parameter
     * @return result
     * @throws IOException if an error occurs
     */
    public static DataTable read(String filePath) throws IOException {
        String pdfText = "";
        
        // 1. Open the PDF document and extract ALL the text into one giant string
        // (PDDocument must be closed, so we use try-with-resources)
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            pdfText = stripper.getText(document);
        }

        // 2. Split that giant string into individual lines based on the 'enter' key (newline)
        String[] lines = pdfText.split("\\r?\\n");
        if (lines.length == 0 || pdfText.trim().isEmpty()) {
            return new DataTable(new ArrayList<>(), new ArrayList<>());
        }

        // 3. Assume the very first line contains our headers.
        String headerLine = lines[0].trim();
        
        // "\\s+" is a regular expression that means "split whenever there is one or more spaces/tabs"
        // TODO: A known limitation here is that if a single value has a space (like "John Doe"), 
        // it will be accidentally split into two columns. We accept this trade-off for simplicity in V2!
        String[] headerArray = headerLine.split("\\s+"); 
        List<String> headers = List.of(headerArray);

        // 4. Parse the remaining lines as data rows
        List<Map<String, String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            String rowLine = lines[i].trim();
            if (rowLine.isEmpty()) continue;

            String[] values = rowLine.split("\\s+");
            Map<String, String> rowMap = new HashMap<>();

            for (int j = 0; j < headers.size(); j++) {
                // Safely grab the value, or empty string if it's missing
                String value = (j < values.length) ? values[j] : "";
                rowMap.put(headers.get(j), value);
            }
            rows.add(rowMap);
        }

        // 5. Return our fully assembled DataTable!
        return new DataTable(headers, rows);
    }
}
