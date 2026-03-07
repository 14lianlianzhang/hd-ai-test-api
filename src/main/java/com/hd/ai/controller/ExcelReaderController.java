package com.hd.ai.controller;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.util.*;

@RestController
@RequestMapping("/api/excel")
public class ExcelReaderController {

    @GetMapping("/read")
    public Map<String, Object> readExcel() {
        Map<String, Object> result = new HashMap<>();

        try (FileInputStream fis = new FileInputStream("/home/admin/.openclaw/workspace/自动化跟踪---08f298ba-3ca1-4c7d-8759-bfcc4bd27363.xlsx");
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            List<Map<String, String>> data = new ArrayList<>();
            List<String> headers = new ArrayList<>();

            // 读取表头
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    headers.add(getCellValue(headerRow.getCell(i)));
                }
            }

            // 读取数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> rowData = new HashMap<>();
                for (int j = 0; j < headers.size() && j < row.getPhysicalNumberOfCells(); j++) {
                    rowData.put(headers.get(j), getCellValue(row.getCell(j)));
                }
                data.add(rowData);
            }

            result.put("success", true);
            result.put("headers", headers);
            result.put("data", data);
            result.put("totalRows", data.size());

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}