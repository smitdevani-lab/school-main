package com.sms.util;

import com.sms.dto.StudentDetail;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

public class ExcelGenerator {

    public static ByteArrayInputStream studentsToExcel(List<StudentDetail> students) {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Students");

            // Header
            Row headerRow = sheet.createRow(0);

            String[] columns = {
                    "School Name",
                    "Division",
                    "Student Name",
                    "DOB",
                    "Roll No",
                    "Gender"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Data
            int rowIdx = 1;
            for (StudentDetail student : students) {

                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(student.getSchoolName());
                row.createCell(1).setCellValue(student.getDiv());
                row.createCell(2).setCellValue(student.getStudentName());
                row.createCell(3).setCellValue(student.getDob().toString());
                row.createCell(4).setCellValue(student.getRollNo());
                row.createCell(5).setCellValue(student.getGender().name());
            }

            workbook.write(out);

            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Failed to export data to Excel", e);
        }
    }
}