package com.sms.service.impl;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.dto.StudentDetail;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.entity.AcademicClass;
import com.sms.entity.Student;
import com.sms.mapper.StudentMapper;
import com.sms.model.RequestData;
import com.sms.repository.ClassRepository;
import com.sms.repository.StudentRepository;
import com.sms.service.IStudentService;
import com.sms.util.CommonConstant;
import com.sms.util.DynamicColumnUtil;
import com.sms.util.ExcelHelper;
import com.sms.util.PageableUtil;
import com.sms.util.SortSearchUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements IStudentService {

    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final StudentMapper studentMapper;
    private final ObjectMapper objectMapper;

    @Override
    public StudentDto createStudent(StudentRequestDto dto) {

        AcademicClass academicClass = classRepository.findById(dto.getAcademicClassId())
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.ACADAMIC_CLASS_NOT_FOUND));

        Student student = studentMapper.mapToEntity(dto);
        student.setAcademicClass(academicClass);

        return studentMapper.mapToDto(studentRepository.save(student));
    }

    @Override
    public StudentDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND));

        return studentMapper.mapToDto(student);
    }

    @Override
    public ResponseEntity<Object> fetchStudents(RequestData requestData) {
        // fetchOrderPreFilters(requestData);

        validateFetchRequestData(requestData);

        List<Map<String, Object>> dynamicStudentResponse;

        Pageable pageable = PageableUtil.preparePageable(requestData);

        Specification<Object> defaultSpec = SortSearchUtil.buildFilterSortSpec(requestData, Student.class);
        Specification<Object> specFinal = Specification.where(defaultSpec);

        Page<Student> modulePage;
        try {
            modulePage = studentRepository.findAll(specFinal, pageable);
            // modulePage = studentRepository.findAll(pageable);
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if (!requestData.getColumns().isEmpty()) {
            dynamicStudentResponse = createDynamicStudentResponse(requestData,
                    modulePage.getContent());
            // return
            // SuccessOrErrorResponseUtil.buildSuccessResponseEntity(dynamicStudentResponse,
            // HttpStatus.OK,
            // dynamicStudentResponse.size(), modulePage.getTotalElements(), null);
            return ResponseEntity.ok(dynamicStudentResponse);
        } else {
            List<StudentDto> studentDtoList = studentMapper.listToMapStudent(modulePage.getContent());
            // return SuccessOrErrorResponseUtil.buildSuccessResponseEntity(orderDtoList,
            // HttpStatus.OK,
            // orderDtoList.size(), modulePage.getTotalElements(), null);
            return ResponseEntity.ok(studentDtoList);
        }
    }

    public List<Map<String, Object>> createDynamicStudentResponse(RequestData requestData,
            List<Student> schools) {
        List<Map<String, Object>> dynamicResponse = new ArrayList<>();
        if (requestData.getColumns() != null) {
            List<String> schoolColumns = new ArrayList<>();

            for (Map.Entry<String, List<String>> entry : requestData.getColumns().entrySet()) {
                schoolColumns.add(entry.getKey());
            }

            if (!schoolColumns.isEmpty()) {
                dynamicResponse = schools
                        .stream()
                        .map(school -> {
                            try {
                                return DynamicColumnUtil.convertToDynamicColumnResponse(school,
                                        requestData.getColumns());
                            } catch (ReflectiveOperationException e) {
                                throw new IllegalArgumentException(e);
                            }
                        })
                        .toList();
            }
        }
        return dynamicResponse;
    }

    @Override
    public StudentDto updateStudent(Long id, StudentRequestDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND));

        studentMapper.updateStudent(dto, student);

        return studentMapper.mapToDto(studentRepository.save(student));
    }

    @Override
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND);
        }
        studentRepository.deleteById(id);
    }

    @Override
    public List<StudentDetail> getStudentDetails() {
        return studentRepository.getStudentDetails();
    }

    @Override
    public void importExcel(MultipartFile file) {

        try (InputStream is = file.getInputStream();
                Workbook workbook = ExcelHelper.getWorkbook(is)) {

            Sheet sheet = (Sheet) workbook.getSheetAt(0);

            Iterator<Row> rows = sheet.iterator();

            List<StudentRequestDto> studentRequestDtos = new ArrayList<>();

            // Read Header Row
            Row headerRow = rows.next();

            Map<String, Integer> columnMap = new HashMap<>();

            for (Cell cell : headerRow) {

                columnMap.put(
                        cell.getStringCellValue().trim(),
                        cell.getColumnIndex());
            }

            // Read Data Rows
            while (rows.hasNext()) {

                Row row = rows.next();

                // Skip Empty Row
                if (isRowEmpty(row)) {
                    continue;
                }

                StudentRequestDto studentRequestDto = new StudentRequestDto();

                studentRequestDto.setAcademicClassId(
                        getLongCellValue(row, columnMap, "academicClassId"));

                studentRequestDto.setRollNumber(
                        getIntegerCellValue(row, columnMap, "rollNumber"));

                studentRequestDto.setFirstName(
                        getStringCellValue(row, columnMap, "firstName"));

                studentRequestDto.setLastName(
                        getStringCellValue(row, columnMap, "lastName"));

                studentRequestDto.setGender(
                        getStringCellValue(row, columnMap, "gender"));

                studentRequestDto.setDateOfBirth(
                        getLocalDateCellValue(row, columnMap, "dateOfBirth"));

                studentRequestDto.setAdmissionDate(
                        getLocalDateCellValue(row, columnMap, "admissionDate"));

                studentRequestDto.setGuardianName(
                        getStringCellValue(row, columnMap, "guardianName"));

                studentRequestDto.setGuardianPhone(
                        getStringCellValue(row, columnMap, "guardianPhone"));

                studentRequestDto.setStatus(
                        getStringCellValue(row, columnMap, "status"));

                studentRequestDtos.add(studentRequestDto);
            }

            Set<Student> students = new HashSet<>();
            for (StudentRequestDto dto : studentRequestDtos) {
                AcademicClass academicClass = classRepository.findById(dto.getAcademicClassId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                String.format("Academic class with id %s not found", dto.getAcademicClassId())));
                Student student = studentMapper.mapToEntity(dto);
                student.setAcademicClass(academicClass);
                students.add(student);
            }

            studentRepository.saveAll(students);
            log.info("{} students imported successfully", students.size());

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to import Excel: " + e.getMessage());
        }
    }


    private String getStringCellValue(
            Row row,
            Map<String, Integer> columnMap,
            String columnName) {

        Integer columnIndex = columnMap.get(columnName);

        if (columnIndex == null) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        DataFormatter dataFormatter = new DataFormatter();

        return dataFormatter.formatCellValue(cell).trim();
    }

    private Integer getIntegerCellValue(
            Row row,
            Map<String, Integer> columnMap,
            String columnName) {

        Integer columnIndex = columnMap.get(columnName);

        if (columnIndex == null) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        return (int) cell.getNumericCellValue();
    }

    private Long getLongCellValue(
            Row row,
            Map<String, Integer> columnMap,
            String columnName) {

        Integer columnIndex = columnMap.get(columnName);

        if (columnIndex == null) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        return (long) cell.getNumericCellValue();
    }

    private LocalDate getLocalDateCellValue(
            Row row,
            Map<String, Integer> columnMap,
            String columnName) {

        Integer columnIndex = columnMap.get(columnName);

        if (columnIndex == null) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        // Excel Date Format
        if (cell.getCellType() == CellType.NUMERIC
                && DateUtil.isCellDateFormatted(cell)) {

            return cell.getDateCellValue()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }

        // String Date Format (yyyy-MM-dd)
        return LocalDate.parse(cell.toString().trim());
    }

    private boolean isRowEmpty(Row row) {

        if (row == null) {
            return true;
        }

        for (Cell cell : row) {

            if (cell != null
                    && cell.getCellType() != CellType.BLANK
                    && !cell.toString().trim().isEmpty()) {

                return false;
            }
        }

        return true;
    }

}
