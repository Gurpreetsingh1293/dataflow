# DataFlow Framework V3

DataFlow is a lightweight, beginner-friendly Java framework designed to simplify the reading, transforming, and exporting of tabular data. 

**New in V3:** DataFlow is now also a project maintenance tool! It features a built-in dependency checker that scans your `pom.xml`, talks to Maven Central, and can automatically update your libraries to their latest stable versions.

## 🗂️ Project Structure

The project has been carefully organized into distinct packages, each with a single responsibility. Here's a breakdown of the entire architecture:

```text
com.dataflow
├── core
│   ├── DataFlow.java           # The main entry point to see the framework in action.
│   └── DataTable.java          # The central, unified data model (headers + rows).
├── deps                        # [NEW in V3] Dependency Maintenance Tools
│   ├── Dependency.java         # A data model (Record) holding dependency info.
│   ├── DependencyChecker.java  # Orchestrates checking and updating dependencies.
│   ├── MavenCentralClient.java # Communicates with the external Maven Central Search API.
│   ├── PomParser.java          # Extracts <dependency> blocks from the pom.xml using DOM parsing.
│   └── PomUpdater.java         # Rewrites the pom.xml with new versions while preserving formatting.
├── pipeline
│   └── Pipeline.java           # A chainable API for transforming and filtering DataTables.
├── readers
│   ├── CsvReader.java          # Parses CSV files into DataTables.
│   ├── JsonReader.java         # Parses JSON arrays of objects into DataTables.
│   ├── ExcelReader.java        # Parses Microsoft Excel (.xlsx) files via Apache POI.
│   └── PdfReader.java          # Extracts tables from PDF files via Apache PDFBox.
├── writers
│   ├── CsvWriter.java          # Exports DataTables back to CSV files.
│   ├── JsonWriter.java         # Exports DataTables to pretty-printed JSON arrays.
│   ├── ExcelWriter.java        # Exports DataTables to new .xlsx workbooks.
│   └── PdfWriter.java          # Exports DataTables to professionally formatted PDFs.
└── cli
    └── DataFlowCLI.java        # A command-line interface powered by Picocli.
```

---

## 🛠️ Dependency Management (V3 Feature)

DataFlow can now manage its own (and other projects') Maven dependencies. By running the `--check-deps` command, the framework will:
1. Parse your `pom.xml`
2. Fetch the latest stable versions from the Maven Central REST API
3. Print a clean, readable report telling you what needs updating
4. Automatically apply the updates if you pass `--auto-update`

---

## 🧠 Core Components

### 1. `DataTable`
The `DataTable` class is the heart of the framework. Whenever you read a file (regardless of its format), it is instantly converted into a `DataTable` object. 
- It stores a `List<String>` of **headers** to maintain strict column ordering.
- It stores a `List<Map<String, String>>` of **rows**, mapping column names to cell values.
- It handles exporting via its `exportTo(format, filePath)` method.

### 2. `Pipeline`
The `Pipeline` class provides a fluid, chainable interface for manipulating the data inside a `DataTable` before exporting it. 
Supported operations include:
- `.filter(Predicate)`: Keep only rows that match a specific condition.
- `.transform(Function)`: Modify cell values (e.g., uppercase a column, perform math).
- `.sort(Comparator)`: Reorder the rows based on specific columns.
- `.limit(int)`: Keep only a maximum number of rows.
- `.execute()`: Finishes the pipeline and returns the modified `DataTable`.

---

## 📖 Readers & ✍️ Writers

The framework abstracts the complexities of parsing and generating different file formats. It relies on robust open-source libraries:
- **CSV & JSON**: Uses native Java NIO and `Jackson` (`jackson-databind`) for fast text processing.
- **Excel (.xlsx)**: Uses `Apache POI` (`poi-ooxml`) to parse and generate Excel workbooks with proper cell styling.
- **PDF (.pdf)**: Uses `Apache PDFBox` to extract text blocks, and `OpenPDF` to generate fresh, heavily-formatted PDF documents with tables and headers.

---

## 🚀 How to Run the Example

The `com.dataflow.core.DataFlow` class contains an end-to-end example that demonstrates the full power of the framework.

To see it in action, open your terminal in the project root and run:
```bash
# Compile the project
mvn clean compile

# Run the DataFlow example
mvn exec:java "-Dexec.mainClass=com.dataflow.core.DataFlow"
```

**What happens in the example?**
1. Generates a dummy `test_input.csv` file.
2. Reads the CSV into a `DataTable` and exports it to `intermediate.xlsx`.
3. Reads the Excel file back into memory.
4. Applies a `Pipeline` to filter out non-Developers and uppercase their names.
5. Exports the final refined data out to a beautifully formatted PDF file (`final_output.pdf`).

---

## 💻 Command-Line Interface (CLI)

You can also use DataFlow as a standalone command-line tool. It is powered by `Picocli` and provides simple arguments to convert and filter files, and now, to manage dependencies!

**Checking and Updating Dependencies (V3):**
```bash
# Check if your pom.xml has outdated dependencies
mvn exec:java "-Dexec.mainClass=com.dataflow.cli.DataFlowCLI" "-Dexec.args=--check-deps pom.xml"

# Check and automatically update the pom.xml file!
mvn exec:java "-Dexec.mainClass=com.dataflow.cli.DataFlowCLI" "-Dexec.args=--check-deps pom.xml --auto-update"
```

**Converting Files (V1/V2):**
```bash
# Convert a CSV to JSON and apply a basic filter
mvn exec:java "-Dexec.mainClass=com.dataflow.cli.DataFlowCLI" "-Dexec.args=-i input.csv -e output.json -f Age>20"
```

**Available Flags:**
- `--check-deps`: The path to the `pom.xml` you want to check.
- `--auto-update`: Automatically overwrite the `pom.xml` with newer dependency versions.
- `-i` / `--input`: The path to the data file you want to read.
- `-e` / `--export`: The path to the data file you want to generate.
- `-f` / `--filter`: A simple string filter (e.g., `Role=Developer` or `Age>25`).

---

## 📦 Dependencies
This project uses Maven. The primary dependencies located in your `pom.xml` are:
- `jackson-databind` (JSON handling, and now Maven API JSON parsing)
- `picocli` (CLI parsing)
- `poi-ooxml` (Excel support)
- `pdfbox` (PDF text extraction)
- `openpdf` (PDF generation)
- `log4j-core` (Underlying logger for Apache POI)
