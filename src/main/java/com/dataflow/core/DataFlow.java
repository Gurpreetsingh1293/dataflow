package com.dataflow.core;

import com.dataflow.pipeline.Pipeline;
import com.dataflow.readers.CsvReader;
import com.dataflow.readers.ExcelReader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Main entry point for the DataFlow framework.
 */
public class DataFlow {

    /**
     * Default constructor.
     */
    public DataFlow() {}

    /**
     * Reads a file and returns a pipeline for operations.
     * @param filePath path to the input file
     * @return Pipeline instance ready for chaining
     * @throws Exception if an error occurs
     */
    public static Pipeline read(String filePath) throws Exception {
        if (filePath.endsWith(".csv")) return new Pipeline(com.dataflow.readers.CsvReader.read(filePath));
        if (filePath.endsWith(".xlsx")) return new Pipeline(com.dataflow.readers.ExcelReader.read(filePath));
        if (filePath.endsWith(".json")) return new Pipeline(com.dataflow.readers.JsonReader.read(filePath));
        if (filePath.endsWith(".pdf")) return new Pipeline(com.dataflow.readers.PdfReader.read(filePath));
        throw new IllegalArgumentException("Unsupported file format: " + filePath);
    }
    /**
     * main method.
     * @param args parameter
     * @throws Exception if an error occurs
     */
    public static void main(String[] args) throws Exception {
        System.out.println("--- Starting DataFlow V2 Example ---");

        // 1. Create our starting data as a dummy CSV file
        String dummyCsv = "Name,Age,Role\n" +
                "Alice,30,Developer\n" +
                "Bob,25,Designer\n" +
                "Charlie,35,Manager\n" +
                "Diana,28,Developer";

        Path inputPath = Path.of("test_input.csv");
        Files.writeString(inputPath, dummyCsv);
        System.out.println("1. Created starting file: test_input.csv");

        // 2. Read the CSV and immediately export it to Excel to test our ExcelWriter!
        DataTable table1 = CsvReader.read("test_input.csv");
        table1.exportTo("xlsx", "intermediate.xlsx");
        System.out.println("2. Read CSV and instantly exported to Excel (intermediate.xlsx)!");

        // 3. Read the Excel file back into memory to test our ExcelReader!
        DataTable table2 = ExcelReader.read("intermediate.xlsx");
        System.out.println("3. Read the Excel file back into memory. Rows found: " + table2.getRows().size());

        // 4. Use our Pipeline API to modify the data
        Pipeline pipeline = new Pipeline(table2);
        DataTable finalTable = pipeline
                .filter(row -> "Developer".equals(row.get("Role")))
                .transform(row -> {
                    // Update the Name column in our row to UPPERCASE
                    row.put("Name", row.get("Name").toUpperCase());
                    return row;
                })
                .execute();

        System.out.println("4. Pipeline applied! Filtered for Developers and uppercased their names.");
        System.out.println("   Rows remaining: " + finalTable.getRows().size());

        // 5. Export the final result to our brand new PDF Writer!
        finalTable.exportTo("pdf", "final_output.pdf");
        System.out.println("5. Exported final results to: final_output.pdf");

        System.out.println("--- Success! Open final_output.pdf to see your data beautifully formatted. ---");
    }
}
