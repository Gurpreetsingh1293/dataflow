package com.dataflow.readers;

import com.dataflow.core.DataTable;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ExcelReader uses Apache POI to open a .xlsx file and turn it into our DataTable.
 */
public class ExcelReader {

    /**
     * Default constructor.
     */
    public ExcelReader() {}

    /**
     * read method.
     * @param filePath parameter
     * @return result
     * @throws Exception if an error occurs
     */
    public static DataTable read(String filePath) throws Exception {
        // We use a DataFormatter to ensure numbers like '30' don't get accidentally 
        // read as '30.0' which is a common quirk with Excel cell types!
        DataFormatter formatter = new DataFormatter();

        // 1. Open the Excel file and grab the very first sheet
        // (We use a try-with-resources block here so Java automatically closes the file for us)
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
             
            Sheet sheet = workbook.getSheetAt(0);
            
            // 2. The first row (index 0) contains our headers
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                // If the sheet is totally empty, return an empty table
                return new DataTable(new ArrayList<>(), new ArrayList<>());
            }
            
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(formatter.formatCellValue(cell).trim());
            }
            
            // 3. Loop through the rest of the rows to get our actual data
            List<Map<String, String>> rows = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                
                // Skip completely blank rows
                if (row == null) {
                    continue; 
                }
                
                Map<String, String> rowMap = new HashMap<>();
                
                // Match each cell value to its corresponding header
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    String value = formatter.formatCellValue(cell).trim();
                    rowMap.put(headers.get(j), value);
                }
                
                rows.add(rowMap);
            }
            
            // 4. Return our newly populated DataTable!
            return new DataTable(headers, rows);
        }
    }
}
