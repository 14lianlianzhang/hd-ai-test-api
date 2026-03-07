package com.hd.ai;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;

public class ReadExcel {
    public static void main(String[] args) {
        String filePath = "/home/admin/.openclaw/workspace/自动化跟踪---08f298ba-3ca1-4c7d-8759-bfcc4bd27363.xlsx";

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // 读取表头
            Row headerRow = sheet.getRow(0);
            System.out.println("=== 表头 ===");
            if (headerRow != null) {
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    System.out.println("列" + i + ": " + getCellValue(headerRow.getCell(i)));
                }
            }
            System.out.println();

            // 读取前3行数据
            System.out.println("=== 数据行 (前3行) ===");
            for (int i = 1; i <= Math.min(3, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                System.out.println("--- 行 " + i + " ---");
                if (headerRow != null) {
                    for (int j = 0; j < headerRow.getPhysicalNumberOfCells(); j++) {
                        String header = getCellValue(headerRow.getCell(j));
                        String value = getCellValue(row.getCell(j));
                        System.out.println(header + ": " + value);
                    }
                }
                System.out.println();
            }

        } catch (Exception e) {
            System.err.println("读取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default: return "";
        }
    }
}