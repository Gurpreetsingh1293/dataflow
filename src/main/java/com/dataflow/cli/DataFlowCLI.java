package com.dataflow.cli;

import com.dataflow.core.DataTable;
import com.dataflow.deps.DependencyChecker;
import com.dataflow.pipeline.Pipeline;
import com.dataflow.readers.CsvReader;
import com.dataflow.readers.ExcelReader;
import com.dataflow.readers.JsonReader;
import com.dataflow.readers.PdfReader;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.concurrent.Callable;

/**
 * DataFlowCLI is the Command Line Interface for our framework.
 * By using Picocli, we just add @Option annotations and it automatically 
 * handles parsing the arguments and generating a helpful menu!
 */
@Command(name = "dataflow", mixinStandardHelpOptions = true, version = "1.0",
        description = "Reads, filters, and exports data files cleanly, AND maintains your dependencies!")
/**
 * DataFlowCLI implementation.
 */
public class DataFlowCLI implements Callable<Integer> {

    // V3 Updates: We added a dependency checking feature!
    @Option(names = {"--check-deps"}, description = "Checks the provided pom.xml for outdated dependencies")
    private String pomPath;

    @Option(names = {"--auto-update"}, description = "Automatically updates the pom.xml with new versions")
    private boolean autoUpdate;

    // V1/V2 Features: Notice we changed required = true to false, so --check-deps can run on its own!
    @Option(names = {"-i", "--input"}, description = "The input file (.csv, .json, .xlsx, or .pdf)")
    private String inputFile;

    @Option(names = {"-e", "--export"}, description = "The output file (.csv, .json, .xlsx, or .pdf)")
    private String exportFile;

    @Option(names = {"-f", "--filter"}, description = "Optional filter, e.g., 'Age=30' or 'Age>20'")
    private String filter;

    @Override
    /**
     * call method.
     * @return result
     * @throws Exception if an error occurs
     */
    public Integer call() throws Exception {
        
        // V3: If the user passed the --check-deps flag, we run our new DependencyChecker and exit!
        if (pomPath != null) {
            DependencyChecker.run(pomPath, autoUpdate);
            return 0; // 0 means success in terminal land!
        }
        
        // V1/V2: Because we made -i and -e optional in Picocli, we must manually enforce them here.
        if (inputFile == null || exportFile == null) {
            System.err.println("Error: Missing required arguments. You must provide both -i (input) and -e (export).");
            return 1; // 1 means error!
        }

        System.out.println("-> Reading data from: " + inputFile);
        
        DataTable table;
        String lowerInput = inputFile.toLowerCase();
        if (lowerInput.endsWith(".csv")) {
            table = CsvReader.read(inputFile);
        } else if (lowerInput.endsWith(".json")) {
            table = JsonReader.read(inputFile);
        } else if (lowerInput.endsWith(".xlsx")) {
            table = ExcelReader.read(inputFile);
        } else if (lowerInput.endsWith(".pdf")) {
            table = PdfReader.read(inputFile);
        } else {
            System.err.println("Error: Input file must be .csv, .json, .xlsx, or .pdf");
            return 1;
        }

        // Apply our basic filter if the user provided one
        if (filter != null) {
            System.out.println("-> Applying filter: " + filter);
            Pipeline pipeline = new Pipeline(table);
            
            // To keep our framework simple and beginner-friendly, 
            // we will just do some basic String splitting to figure out what they want!
            if (filter.contains("=")) {
                String[] parts = filter.split("=");
                String col = parts[0].trim();
                String val = parts[1].trim();
                
                // Keep only rows where the column exactly matches the value
                pipeline = pipeline.filter(row -> val.equals(row.get(col)));
            } else if (filter.contains(">")) {
                String[] parts = filter.split(">");
                String col = parts[0].trim();
                int val = Integer.parseInt(parts[1].trim());
                
                // Keep only rows where the column's number is greater than our value
                pipeline = pipeline.filter(row -> {
                    String rowVal = row.get(col);
                    if (rowVal == null || rowVal.isEmpty()) return false;
                    try {
                        return Integer.parseInt(rowVal.trim()) > val;
                    } catch (NumberFormatException e) {
                        return false; // Skip rows that aren't valid numbers
                    }
                });
            } else {
                System.out.println("Warning: Only '=' and '>' filters are currently supported!");
            }
            table = pipeline.execute();
        }

        // Figure out what format they want based on the file extension they typed
        String lowerExport = exportFile.toLowerCase();
        String format = "json"; // Default fallback
        if (lowerExport.endsWith(".csv")) format = "csv";
        else if (lowerExport.endsWith(".xlsx")) format = "xlsx";
        else if (lowerExport.endsWith(".pdf")) format = "pdf";
        
        System.out.println("-> Exporting data to: " + exportFile);
        
        table.exportTo(format, exportFile);
        
        System.out.println("-> Success! Pipeline complete.");
        return 0;
    }

    /**
     * main method.
     * @param args parameter
     */
    public static void main(String[] args) {
        // This single line hands control over to Picocli, which parses the args and calls our call() method
        int exitCode = new CommandLine(new DataFlowCLI()).execute(args);
        System.exit(exitCode);
    }
}
