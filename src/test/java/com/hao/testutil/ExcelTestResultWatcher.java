package com.hao.testutil;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ghi PASS/FAIL từ JUnit vào file Excel test case mẫu bên ngoài workspace.
 *
 * Cấu hình qua JVM args hoặc environment variables:
 * - testcase.excel.path / TESTCASE_EXCEL_PATH (bat buoc)
 * - testcase.excel.sheet (mac dinh: sheet dau tien)
 * - testcase.excel.caseColumn (mac dinh: Ma test case)
 * - testcase.excel.actualColumn (mac dinh: Ket qua thuc te)
 * - testcase.excel.noteColumn (mac dinh: Ghi chu chay test)
 */
public class ExcelTestResultWatcher implements TestWatcher {

    private static final Pattern TC_PATTERN = Pattern.compile("(TC\\d{3})", Pattern.CASE_INSENSITIVE);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();
    private static final Object FILE_LOCK = new Object();
    private static final AtomicBoolean PATH_WARNING_PRINTED = new AtomicBoolean(false);

    @Override
    public void testSuccessful(ExtensionContext context) {
        writeResult(context, "PASS", "");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String reason = cause == null ? "" : safe(cause.getMessage());
        writeResult(context, "FAIL", reason);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        String reason = cause == null ? "" : safe(cause.getMessage());
        writeResult(context, "SKIPPED", reason);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        writeResult(context, "DISABLED", safe(reason.orElse("")));
    }

    private void writeResult(ExtensionContext context, String status, String reason) {
        String testCaseId = extractTestCaseId(context);
        if (testCaseId == null) {
            return;
        }

        Path excelPath = resolveExcelPath();
        if (excelPath == null) {
            if (PATH_WARNING_PRINTED.compareAndSet(false, true)) {
                System.out.println("[ExcelTestResultWatcher] Bo qua ghi Excel vi chua cau hinh testcase.excel.path / TESTCASE_EXCEL_PATH");
            }
            return;
        }

        synchronized (FILE_LOCK) {
            try {
                writeToExcel(excelPath, testCaseId, status, reason);
            } catch (Exception ex) {
                System.out.println("[ExcelTestResultWatcher] Khong the ghi ket qua " + testCaseId + " vao Excel: " + ex.getMessage());
            }
        }
    }

    private void writeToExcel(Path excelPath, String testCaseId, String status, String reason) throws Exception {
        if (!Files.exists(excelPath)) {
            throw new IllegalStateException("Khong tim thay file Excel: " + excelPath);
        }

        String sheetName = getPropOrEnv("testcase.excel.sheet", "Danh sách Test Cases");
        String caseHeader = getPropOrEnv("testcase.excel.caseColumn", "ID");
        String actualHeader = getPropOrEnv("testcase.excel.actualColumn", "Kết quả thực tế");
        String noteHeader = getPropOrEnv("testcase.excel.noteColumn", "TESTCASE_EXCEL_NOTE_COLUMN");

        if (caseHeader == null || caseHeader.isBlank()) {
            caseHeader = "Ma test case";
        }
        if (actualHeader == null || actualHeader.isBlank()) {
            actualHeader = "Kết quả thực tế";
        }
        if (noteHeader == null || noteHeader.isBlank()) {
            noteHeader = "Ghi chu chay test";
        }

        try (InputStream in = Files.newInputStream(excelPath);
             Workbook workbook = WorkbookFactory.create(in)) {

            Sheet sheet = resolveSheet(workbook, sheetName);
            if (sheet == null) {
                throw new IllegalStateException("Khong tim thay sheet: " + sheetName);
            }

            Row headerRow = sheet.getRow(2);
            if (headerRow == null) {
                throw new IllegalStateException("Dong header (dong 1) khong ton tai trong file Excel.");
            }

            int caseColIdx = findColumnIndex(headerRow, caseHeader);
            int actualColIdx = findColumnIndex(headerRow, actualHeader);
            int noteColIdx = findColumnIndex(headerRow, noteHeader);

            if (caseColIdx < 0) {
                throw new IllegalStateException("Khong tim thay cot case: " + caseHeader);
            }
            if (actualColIdx < 0) {
                throw new IllegalStateException("Khong tim thay cot ket qua thuc te: " + actualHeader);
            }

            Row targetRow = findTestCaseRow(sheet, caseColIdx, testCaseId);
            if (targetRow == null) {
                throw new IllegalStateException("Khong tim thay test case " + testCaseId + " trong cot " + caseHeader);
            }

            Cell actualCell = getOrCreateCell(targetRow, actualColIdx);
            actualCell.setCellValue(status);

            if (noteColIdx >= 0) {
                Cell noteCell = getOrCreateCell(targetRow, noteColIdx);
                String now = LocalDateTime.now().format(TS_FORMAT);
                if (reason == null || reason.isBlank()) {
                    noteCell.setCellValue("Updated at " + now);
                } else {
                    noteCell.setCellValue("Updated at " + now + " - " + reason);
                }
            }

            try (OutputStream out = Files.newOutputStream(excelPath)) {
                workbook.write(out);
            }
        }
    }

    private static String extractTestCaseId(ExtensionContext context) {
        String method = context.getTestMethod().map(m -> m.getName()).orElse("");
        Matcher matcher = TC_PATTERN.matcher(method);
        if (matcher.find()) {
            return matcher.group(1).toUpperCase();
        }

        String displayName = context.getDisplayName();
        Matcher matcher2 = TC_PATTERN.matcher(displayName == null ? "" : displayName);
        if (matcher2.find()) {
            return matcher2.group(1).toUpperCase();
        }

        return null;
    }

    private static int findColumnIndex(Row headerRow, String columnName) {
        for (Cell cell : headerRow) {
            String value = DATA_FORMATTER.formatCellValue(cell).trim();
            if (value.equalsIgnoreCase(columnName.trim())) {
                return cell.getColumnIndex();
            }
        }
        return -1;
    }

    private static Row findTestCaseRow(Sheet sheet, int caseColIdx, String testCaseId) {
        int first = sheet.getFirstRowNum() + 1;
        int last = sheet.getLastRowNum();
        for (int i = first; i <= last; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Cell caseCell = row.getCell(caseColIdx);
            String value = DATA_FORMATTER.formatCellValue(caseCell).trim();
            if (!value.isEmpty() && value.toUpperCase().contains(testCaseId)) {
                return row;
            }
        }
        return null;
    }

    private static Sheet resolveSheet(Workbook workbook, String sheetName) {
        if (sheetName != null && !sheetName.isBlank()) {
            return workbook.getSheet(sheetName);
        }
        return workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
    }

    private static Cell getOrCreateCell(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx);
        return cell != null ? cell : row.createCell(colIdx);
    }

    private static Path resolveExcelPath() {
        String raw = getPropOrEnv("testcase.excel.path", "TESTCASE_EXCEL_PATH");
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return Paths.get(raw.trim());
    }

    private static String getPropOrEnv(String propName, String envName) {
        String byProp = System.getProperty(propName);
        if (byProp != null && !byProp.isBlank()) {
            return byProp;
        }
        return System.getenv(envName);
    }

    private static String safe(String value) {
        if (value == null) {
            return "";
        }
        String oneLine = value.replace('\n', ' ').replace('\r', ' ').trim();
        return oneLine.length() > 180 ? oneLine.substring(0, 180) : oneLine;
    }
}
