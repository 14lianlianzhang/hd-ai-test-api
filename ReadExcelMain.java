import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.util.*;

public class ReadExcelMain {
    public static void main(String[] args) {
        String filePath = "/home/admin/.openclaw/workspace/自动化跟踪---08f298ba-3ca1-4c7d-8759-bfcc4bd27363.xlsx";

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // 读取表头
            Row headerRow = sheet.getRow(0);
            List<String> headers = new ArrayList<>();
            if (headerRow != null) {
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    headers.add(getCellValue(headerRow.getCell(i)));
                }
            }

            System.out.println("=== 表头 ===");
            for (int i = 0; i < headers.size(); i++) {
                System.out.println("列" + i + ": " + headers.get(i));
            }
            System.out.println();

            // 读取前5行数据
            System.out.println("=== 数据行 (前5行) ===");
            for (int i = 1; i <= Math.min(5, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                System.out.println("--- 行 " + i + " ---");
                for (int j = 0; j < headers.size() && j < row.getPhysicalNumberOfCells(); j++) {
                    System.out.println(headers.get(j) + ": " + getCellValue(row.getCell(j)));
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

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}