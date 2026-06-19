# DataFlow Framework V1 Plan

Welcome to the project! We're going to build your **DataFlow** framework step-by-step so you understand every single piece. I'm taking your requirements and outlining the exact roadmap we'll follow.

## Proposed Changes

Here is the exact order of how we'll build this, sticking strictly to "no fancy design patterns, just clean readable Java":

### Step 1: Project Structure (Completed)
- **[NEW]** [pom.xml](file:///c:/Users/Mark/Desktop/my%20framework/pom.xml)
  - *What it is:* The Maven configuration file. It tells Java how to build our project and what external libraries we need.
  - *Why it exists:* We included `jackson-databind` for easy JSON reading/writing, and `picocli` so our Command Line Interface is painless to build. For CSV, we'll write a simple custom parser to keep things educational and lightweight!

*(We are currently here!)*

### Step 2: The Core `DataTable` Class
- **[NEW]** `src/main/java/com/dataflow/DataTable.java`
- *What it is:* The heart of our framework. It will hold our data in memory (likely as a List of Maps where each Map represents a row). 
- *Why it exists:* We need a universal format. Whether we read a CSV or a JSON file, we'll convert it into a `DataTable`. That way, our `filter()` and `transform()` methods only ever have to deal with one type of object.

### Step 3: CSV Reader
- **[NEW]** `src/main/java/com/dataflow/CsvReader.java`
- *Goal:* A simple class to read a `.csv` file line by line and convert it into a `DataTable`.

### Step 4: JSON Reader
- **[NEW]** `src/main/java/com/dataflow/JsonReader.java`
- *Goal:* Uses Jackson to read a `.json` file and convert it into a `DataTable`.

### Step 5: The Pipeline API
- *Goal:* We'll add `filter()`, `transform()`, and `exportTo()` methods directly onto our `DataTable` class. This allows us to "chain" methods cleanly, like: `myTable.filter(...).transform(...).exportTo(...)`.

### Step 6: Exporters
- **[NEW]** `src/main/java/com/dataflow/CsvExporter.java` and `JsonExporter.java`
- *Goal:* Takes our `DataTable` and writes it back to disk in the chosen format.

### Step 7: Basic CLI
- **[NEW]** `src/main/java/com/dataflow/cli/DataFlowCli.java`
- *Goal:* Wires up Picocli so you can run the tool from the terminal.

### Step 8: End-to-End Example
- **[NEW]** `src/main/java/com/dataflow/Main.java`
- *Goal:* A simple playground file where you can hit "Run" and see your entire framework in action without using the terminal.

## User Review Required

> [!IMPORTANT]  
> Before we write the actual Java code, please review this roadmap. Does this step-by-step plan make sense? If you are ready, approve this plan, and I'll walk you through creating the core `DataTable` class next!
