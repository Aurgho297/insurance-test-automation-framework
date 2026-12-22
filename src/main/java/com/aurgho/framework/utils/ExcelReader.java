package com.aurgho.framework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads test data from an Excel sheet into the Object[][] shape a TestNG @DataProvider returns.
 * Row 1 is the header and is skipped; every other row becomes one test run.
 */
public final class ExcelReader {

    private ExcelReader() {
    }

    public static Object[][] readSheet(String resourcePath, String sheetName) {
        DataFormatter formatter = new DataFormatter(); // returns every cell as the text you see in Excel

        try (InputStream input = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException(resourcePath + " not found on the classpath");
            }
            try (Workbook workbook = WorkbookFactory.create(input)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + resourcePath);
                }

                int columns = sheet.getRow(0).getLastCellNum();
                List<Object[]> rows = new ArrayList<>();

                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null || formatter.formatCellValue(row.getCell(0)).isBlank()) {
                        continue; // skip empty rows
                    }
                    Object[] values = new Object[columns];
                    for (int c = 0; c < columns; c++) {
                        values[c] = formatter.formatCellValue(row.getCell(c)).trim();
                    }
                    rows.add(values);
                }
                return rows.toArray(new Object[0][]);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resourcePath, e);
        }
    }

    /** Reads a sheet as one map per row: header name -> cell text. Useful when columns vary (e.g. per product). */
    public static List<Map<String, String>> readSheetAsMaps(String resourcePath, String sheetName) {
        Object[][] rows = readSheet(resourcePath, sheetName);
        String[] headers = readHeader(resourcePath, sheetName);
        List<Map<String, String>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, String> m = new LinkedHashMap<>();
            for (int c = 0; c < headers.length; c++) {
                m.put(headers[c], c < row.length && row[c] != null ? row[c].toString() : "");
            }
            result.add(m);
        }
        return result;
    }

    private static String[] readHeader(String resourcePath, String sheetName) {
        DataFormatter formatter = new DataFormatter();
        try (InputStream input = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath);
             Workbook workbook = WorkbookFactory.create(input)) {
            Row header = workbook.getSheet(sheetName).getRow(0);
            String[] names = new String[header.getLastCellNum()];
            for (int c = 0; c < names.length; c++) {
                names[c] = formatter.formatCellValue(header.getCell(c)).trim();
            }
            return names;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read header of " + resourcePath, e);
        }
    }
}
