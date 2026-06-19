package com.dataflow.pipeline;

import com.dataflow.core.DataTable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Pipeline implementation.
 */
public class Pipeline {

    private DataTable dataTable;

    /**
     * Pipeline method.
     * @param dataTable parameter
     */
    public Pipeline(DataTable dataTable) {
        this.dataTable = dataTable;
    }

    /**
     * filter method.
     * @param condition parameter
     * @return result
     */
    public Pipeline filter(Predicate<Map<String, String>> condition) {
        List<Map<String, String>> filteredRows = new ArrayList<>();
        for (Map<String, String> row : dataTable.getRows()) {
            if (condition.test(row)) {
                filteredRows.add(row);
            }
        }
        return new Pipeline(new DataTable(dataTable.getHeaders(), filteredRows));
    }

    /**
     * transform method.
     * @param modifier parameter
     * @return result
     */
    public Pipeline transform(Function<Map<String, String>, Map<String, String>> modifier) {
        List<Map<String, String>> transformedRows = new ArrayList<>();
        for (Map<String, String> row : dataTable.getRows()) {
            transformedRows.add(modifier.apply(row));
        }
        return new Pipeline(new DataTable(dataTable.getHeaders(), transformedRows));
    }
    
    /**
     * sort method.
     * @param comparator parameter
     * @return result
     */
    public Pipeline sort(Comparator<Map<String, String>> comparator) {
        List<Map<String, String>> sortedRows = new ArrayList<>(dataTable.getRows());
        sortedRows.sort(comparator);
        return new Pipeline(new DataTable(dataTable.getHeaders(), sortedRows));
    }
    
    /**
     * limit method.
     * @param maxSize parameter
     * @return result
     */
    public Pipeline limit(int maxSize) {
        List<Map<String, String>> limitedRows = dataTable.getRows().stream().limit(maxSize).collect(Collectors.toList());
        return new Pipeline(new DataTable(dataTable.getHeaders(), limitedRows));
    }

    /**
     * execute method.
     * @return result
     */
    public DataTable execute() {
        return dataTable;
    }
}
