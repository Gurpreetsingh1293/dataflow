package com.dataflow.writers;

import com.dataflow.core.DataTable;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;

/**
 * ExcelWriter takes our DataTable and saves it out as a brand new .xlsx file.
 */
public class ExcelWriter {

    /**
     * Default constructor.
     */
    public ExcelWriter() {}

    /**
     * export method.
     * @param table parameter
     * @param filePath parameter
     * @throws Exception if an error occurs
     */
    public static void export(DataTable table, String filePath) throws Exception {
        // 1. Create a blank Excel workbook and a new sheet inside it
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("DataFlow Export");

            List<String> headers = table.getHeaders();
            
            // 2. Create the very first row (row index 0) to hold our headers
            Row headerRow = sheet.createRow(0);
            
            // Let's do a quick styling trick to make the headers bold!
            CellStyle boldStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            boldStyle.setFont(font);
            
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(boldStyle);
            }

            // 3. Loop through our DataTable and create all the data rows
            List<Map<String, String>> rows = table.getRows();
            for (int i = 0; i < rows.size(); i++) {
                // We add +1 to the row index because row 0 is already taken by the headers!
                Row excelRow = sheet.createRow(i + 1);
                Map<String, String> rowData = rows.get(i);

                // Populate each cell across the row
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = excelRow.createCell(j);
                    // We grab the value using the header name to guarantee perfect column order
                    String value = rowData.getOrDefault(headers.get(j), "");
                    cell.setCellValue(value);
                }
            }

            // 4. Finally, save the workbook file to the user's hard drive
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }
}
