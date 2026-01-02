package com.anu.encrypttool.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.anu.encrypttool.model.OperationLog;

@Service
public class ExcelService {

    public byte[] logsToExcelBytes(List<OperationLog> logs) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Operation Logs");

            // header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Log ID");
            header.createCell(1).setCellValue("User ID");
            header.createCell(2).setCellValue("Operation");
            header.createCell(3).setCellValue("Status");
            header.createCell(4).setCellValue("Timestamp");
            header.createCell(5).setCellValue("Details");

            int rowIdx = 1;
            for (OperationLog log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(log.getLogId());
                row.createCell(1).setCellValue(log.getUserId());
                row.createCell(2).setCellValue(log.getOperationType());
                row.createCell(3).setCellValue(log.getStatus());
                row.createCell(4).setCellValue(
                        log.getTimestamp() != null ? log.getTimestamp().toString() : "");
                row.createCell(5).setCellValue(
                        log.getDetails() != null ? log.getDetails() : "");
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            workbook.close();
            return out.toByteArray();
        }
    }
}
