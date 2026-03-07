package com.hd.ai.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    public static List<String[]> readExcel(String filePath) throws IOException {
        List<String[]> data = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // 读取表头
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                String[] headers = new String[headerRow.getPhysicalNumberOfCells()];
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    headers[i] = getCellValue(headerRow.getCell(i));
                }
                data.add(headers);
            }

            // 读取数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String[] rowData = new String[row.getPhysicalNumberOfCells()];
                for (int j = 0; j < row.getPhysicalNumberOfCells(); j++) {
                    rowData[j] = getCellValue(row.getCell(j));
                }
                data.add(rowData);
            }
        }

        return data;
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    public static void main(String[] args) {
        String filePath = "/home/admin/.openclaw/workspace/自动化跟踪---08f298ba-3ca1-4c7d-8759-bfcc4bd27363.xlsx";

        try {
            List<String[]> data = readExcel(filePath);

            System.out.println("Excel 文件读取成功！");
            System.out.println("总行数: " + data.size());

            // 打印前10行
            int limit = Math.min(10, data.size());
            for (int i = 0; i < limit; i++) {
                System.out.println("行 " + i + ": " + String.join(" | ", data.get(i)));
            }

        } catch (IOException e) {
            System.err.println("读取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}