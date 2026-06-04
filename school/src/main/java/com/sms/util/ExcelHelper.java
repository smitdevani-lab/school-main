package com.sms.util;

import java.io.InputStream;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

public class ExcelHelper {

    public static boolean hasExcelFormat(MultipartFile file) {

        return file.getContentType().equals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    public static Workbook getWorkbook(InputStream is) throws Exception {
        return new XSSFWorkbook(is);
    }
}
