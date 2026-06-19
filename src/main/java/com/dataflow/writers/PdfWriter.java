package com.dataflow.writers;

import com.dataflow.core.DataTable;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;

/**
 * PdfWriter takes our DataTable and uses OpenPDF to generate a nice-looking PDF document.
 */
public class PdfWriter {

    /**
     * Default constructor.
     */
    public PdfWriter() {}

    /**
     * export method.
     * @param table parameter
     * @param filePath parameter
     * @throws Exception if an error occurs
     */
    public static void export(DataTable table, String filePath) throws Exception {
        // 1. Create a new empty PDF Document
        Document document = new Document();

        // 2. Use a FileOutputStream to tell OpenPDF where to save the file
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            // Notice the long class name here: com.lowagie.text.pdf.PdfWriter
            // We use the full name so Java doesn't confuse it with OUR PdfWriter class!
            com.lowagie.text.pdf.PdfWriter.getInstance(document, fos);
            
            document.open();

            // Add a clean, bold title at the top of the PDF page
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("DataFlow Export", titleFont);
            title.setSpacingAfter(20); // Give it some visual breathing room below the title
            document.add(title);

            List<String> headers = table.getHeaders();
            if (headers.isEmpty()) {
                document.add(new Paragraph("No data to export."));
            } else {
                // 3. Create a structured PDF Table with the exact number of columns we need
                PdfPTable pdfTable = new PdfPTable(headers.size());
                pdfTable.setWidthPercentage(100); // Make the table stretch perfectly across the page

                // 4. Fill in the Header Row
                Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
                for (String header : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                    cell.setPadding(5); // A little padding makes tables look much more premium
                    pdfTable.addCell(cell);
                }

                // 5. Loop through our DataTable and fill in the data cells
                for (Map<String, String> row : table.getRows()) {
                    for (String header : headers) {
                        String value = row.getOrDefault(header, "");
                        PdfPCell cell = new PdfPCell(new Phrase(value));
                        cell.setPadding(5);
                        pdfTable.addCell(cell);
                    }
                }

                // Add the fully built table into the PDF document
                document.add(pdfTable);
            }
            
            // 6. Close the document (this is what actually writes the file to the hard drive!)
            document.close();
        }
    }
}
