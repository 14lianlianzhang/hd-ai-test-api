package com.hd.ai;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;

public class ExtractFirstTestCase {
    public static void main(String[] args) {
        String filePath = "/home/admin/.openclaw/workspace/自动化跟踪---08f298ba-3ca1-4c7d-8759-bfcc4bd27363.xlsx";

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.getRow(1); // 第一条数据

            if (row != null) {
                String 模块 = getCellValue(row.getCell(0));
                String 标题 = getCellValue(row.getCell(1));
                String 测试目的 = getCellValue(row.getCell(2));
                String 前置条件 = getCellValue(row.getCell(3));
                String 测试步骤 = getCellValue(row.getCell(4));
                String 预期结果 = getCellValue(row.getCell(5));

                System.out.println("=== 第一条测试用例 ===");
                System.out.println("模块: " + 模块);
                System.out.println("标题: " + 标题);
                System.out.println("测试目的: " + 测试目的);
                System.out.println("\n--- 前置条件 ---");
                System.out.println(前置条件);
                System.out.println("\n--- 测试步骤 ---");
                System.out.println(测试步骤);
                System.out.println("\n--- 预期结果 ---");
                System.out.println(预期结果);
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