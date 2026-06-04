package com.sms.util;

import com.sms.model.Filter;
import jakarta.persistence.Column;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

import static com.sms.util.ClauseBuilder.getFieldPath;
import static com.sms.util.ClauseBuilder.parseNumber;
import static com.sms.util.CommonConstant.FILTER;

@RequiredArgsConstructor
public class Clause {

    private final CriteriaBuilder criteriaBuilder;
    private final Root<Object> root;

    public Predicate jeq(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        if (isDate(filter)) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.equal(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.equal(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,       // expected return type
                        jpaExpressionList.toArray(new Expression[0])
                ),
                filter.getValue().toString()
        );
    }

    public Predicate jne(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        if (isDate(filter)) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.notEqual(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.notEqual(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                ),
                filter.getValue().toString()
        );
    }

    public Predicate jsw(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        return criteriaBuilder.like(
                criteriaBuilder.lower(
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionList.toArray(new Expression[0])
                        )
                ),
                filter.getValue().toString().toLowerCase() + "%"
        );
    }

    public Predicate jew(Filter filter) {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        return criteriaBuilder.like(
                criteriaBuilder.lower(
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionList.toArray(new Expression[0])
                        )
                ),
                "%" + filter.getValue().toString().toLowerCase()
        );
    }

    public Predicate jco(Filter filter) {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        return criteriaBuilder.like(
                criteriaBuilder.lower(
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionList.toArray(new Expression[0])
                        )
                ),
                "%" + filter.getValue().toString().toLowerCase() + "%"
        );
    }

    public Predicate jnco(Filter filter) {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        return criteriaBuilder.notLike(
                criteriaBuilder.lower(
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionList.toArray(new Expression[0])
                        )
                ),
                "%" + filter.getValue().toString().toLowerCase() + "%"
        );
    }

    public Predicate jgt(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        if (isDate(filter)) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.greaterThan(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.greaterThan(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                ),
                String.valueOf(filter.getValue())
        );
    }

    public Predicate jlt(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        if (isDate(filter)) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.lessThan(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.lessThan(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                ),
                String.valueOf(filter.getValue())
        );
    }

    public Predicate jgte(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);


        if (isDate(filter)) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.greaterThanOrEqualTo(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.greaterThanOrEqualTo(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                ),
                String.valueOf(filter.getValue())
        );
    }

    public Predicate jlte(Filter filter) throws ParseException {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);

        boolean isDate = isDate(filter);
        if (isDate) {
            Expression<Date> toDateFromDataBase = getDateConversionExpression(jpaExpressionList);

            return criteriaBuilder.lessThanOrEqualTo(
                    toDateFromDataBase,
                    new SimpleDateFormat("yyyy-MM-dd").parse(filter.getValue().toString())
            );
        }

        return criteriaBuilder.lessThanOrEqualTo(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                ),
                String.valueOf(filter.getValue())
        );
    }

    public Predicate jin(Filter filter) {
        List<Expression<?>> jpaExpressionList = getExpressionForJSONB(filter);
        CriteriaBuilder.In<String> inClause = criteriaBuilder.in(
                criteriaBuilder.function(
                        "jsonb_extract_path_text",
                        String.class,
                        jpaExpressionList.toArray(new Expression[0])
                )
        );

        Collection<?> values;
        if (filter.getValue() instanceof Collection<?>) {
            values = (Collection<?>) filter.getValue();
        } else {
            // Treat the single value as a collection
            values = Arrays.asList(filter.getValue().toString().split("\\s*,\\s*")); // Split by comma for single string inputs
        }

        for (Object value : values) {
            inClause.value(value.toString());
        }
        return inClause;
    }
    private Expression<String> getConcatenatedDateForJSONB(List<Expression<?>> jpaExpressionListYear, List<Expression<?>> jpaExpressionListMonth, List<Expression<?>> jpaExpressionListDay) {
        return criteriaBuilder.concat(
                criteriaBuilder.concat(
                        criteriaBuilder.concat(
                                criteriaBuilder.function(
                                        "jsonb_extract_path_text",
                                        String.class,
                                        jpaExpressionListYear.toArray(new Expression[0])
                                ),
                                criteriaBuilder.literal("-")
                        ),
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionListMonth.toArray(new Expression[0])
                        )
                ),
                criteriaBuilder.concat(
                        criteriaBuilder.literal("-"),
                        criteriaBuilder.function(
                                "jsonb_extract_path_text",
                                String.class,
                                jpaExpressionListDay.toArray(new Expression[0])
                        )
                )
        );
    }

    private List<Expression<?>> getExpressionForJSONB(Filter filter) {
        String[] filterFields = filter.getField().split("\\.");

        assert filterFields.length > 2;

        HashMap<String, String> entityJSONBFieldDetails = collectJSONBFieldsFromRoot(root.getJavaType().getDeclaredFields());
        int firstJSONBField = getFirstJSONBFieldRequest(filterFields, entityJSONBFieldDetails);

        assert firstJSONBField >= 0;

        return createExpressionList(Arrays.copyOfRange(filterFields, 0, firstJSONBField + 1),
                Arrays.copyOfRange(filterFields, firstJSONBField + 1, filterFields.length));
    }

    private List<Expression<?>> createExpressionList(String[] rootArray, String[] nestedKeyArray) {
        List<Expression<?>> jpaExpressionList = new LinkedList<>();
        Path<Object> fieldPath = getFieldPath(String.join(".", rootArray), root);

        jpaExpressionList.add(fieldPath);
        for (String s : nestedKeyArray) {
            jpaExpressionList.add(this.criteriaBuilder.literal(s));
        }

        return jpaExpressionList;
    }

    private static int getFirstJSONBFieldRequest(String[] filterFields, HashMap<String, String> entityJSONBFieldDetails) {
        int firstJSONBField = -1;

        for (int i = 0; i < filterFields.length; i++){
            if(entityJSONBFieldDetails.containsKey(filterFields[i])) {
                firstJSONBField = i;
                break;
            }
        }
        return firstJSONBField;
    }

    private static HashMap<String, String> collectJSONBFieldsFromRoot(Field[] declaredFields) {
        HashMap<String, String> entityJSONBFieldDetails = new HashMap<>();

        for (Field field : declaredFields){
            if(field.isAnnotationPresent(Column.class)){
                if(field.getAnnotation(Column.class).columnDefinition().equals("jsonb")) {
                    entityJSONBFieldDetails.put(field.getName(), "jsonb");
                }
            }
        }

        return entityJSONBFieldDetails;
    }

    private static boolean isDate(Filter filter) {
        String regexMMDD = "\\b\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[1-2][0-9]|3[0-1])\\b";
        String regexMD = "\\b\\d{4}-(0?[1-9]|1[0-2])-(0?[1-9]|[1-2][0-9]|3[0-1])\\b";

        Pattern patternMMDD = Pattern.compile(regexMMDD);
        Pattern patternMD = Pattern.compile(regexMD);
        boolean matches = patternMMDD.matcher(filter.getValue().toString()).matches();
        boolean matches1 = patternMD.matcher(filter.getValue().toString()).matches();
        return matches || matches1;
    }

    private Expression<Date> getDateConversionExpression(List<Expression<?>> jpaExpressionList) {
        List<Expression<?>> jpaExpressionListYear = getExpressionsForYearMonthDay(jpaExpressionList,"0");
        List<Expression<?>> jpaExpressionListMonth = getExpressionsForYearMonthDay(jpaExpressionList,"1");
        List<Expression<?>> jpaExpressionListDay = getExpressionsForYearMonthDay(jpaExpressionList,"2");

        return criteriaBuilder.function("TO_DATE", Date.class,
                getConcatenatedDateForJSONB(jpaExpressionListYear, jpaExpressionListMonth, jpaExpressionListDay),
                criteriaBuilder.literal("YYYY-MM-DD")
        );
    }


    private List<Expression<?>> getExpressionsForYearMonthDay(List<Expression<?>> jpaExpressionList, String position) {
        List<Expression<?>> jpaExpressionListYear = new ArrayList<>(jpaExpressionList);
        jpaExpressionListYear.add(criteriaBuilder.literal(position));
        return jpaExpressionListYear;
    }

    public Predicate in(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        CriteriaBuilder.In<Object> inClause = criteriaBuilder.in(fieldPath);
            Collection<?> rawValues;

            if (filter.getValue() instanceof Collection<?>) {
                rawValues = (Collection<?>) filter.getValue();
            } else {
                // Treat the single value as a collection
                List<Object> singleValueList = new ArrayList<>();
                singleValueList.add(filter.getValue());
                rawValues = singleValueList;
            }

        Collection<Object> val = convertToEnumIfNeeded(rawValues, fieldPath.getJavaType());

        for (Object value : val) {
            inClause.value(value);
        }
        return inClause;
    }

    private Collection<Object> convertToEnumIfNeeded(Collection<?> rawValues, Class<?> fieldType) {
        if (Enum.class.isAssignableFrom(fieldType)) {
            // Assuming fieldType is the Enum class we need
            List<Object> enumValues = new ArrayList<>();
            for (Object rawValue : rawValues) {
                enumValues.add(Enum.valueOf((Class<Enum>) fieldType, rawValue.toString()));
            }
            return enumValues;
        }
        return new ArrayList<>(rawValues); // If not an Enum, return as it is
    }

    public Predicate eq(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        if (fieldPath.getJavaType().equals(LocalDateTime.class) || fieldPath.getJavaType().equals(LocalDate.class)) {
            return deq(filter);
        }
        Expression<Object> expression = criteriaBuilder.literal(filter.getValue());
        return criteriaBuilder.equal(fieldPath, expression);
    }

    public Predicate ne(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        Expression<Object> expression = criteriaBuilder.literal(filter.getValue());
        return criteriaBuilder.notEqual(fieldPath, expression);
    }

    public Predicate sw(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        return criteriaBuilder.like(
                criteriaBuilder.lower(fieldPath.as(String.class)),
                filter.getValue().toString().toLowerCase() + "%"
        );
    }

    public Predicate ew(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        return criteriaBuilder.like(
                criteriaBuilder.lower(fieldPath.as(String.class)),
                "%" + filter.getValue().toString().toLowerCase()
        );
    }

    //contains
    public Predicate co(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        return criteriaBuilder.like(
                criteriaBuilder.lower(fieldPath.as(String.class)),
                "%" + filter.getValue().toString().toLowerCase() + "%"
        );
    }

    //notContains
    public Predicate nco(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        return criteriaBuilder.notLike(
                criteriaBuilder.lower(fieldPath.as(String.class)),
                "%" + filter.getValue().toString().toLowerCase() + "%"
        );
    }

    public Predicate dgt(Filter filter) {
        LocalDate startDateFilterValue = LocalDate.parse(filter.getValue().toString());
        return criteriaBuilder.greaterThan(root.get(filter.getField()), startDateFilterValue.plusDays(1));
    }

    public Predicate dlt(Filter filter) {
        LocalDate endDateFilterValue = LocalDate.parse(filter.getValue().toString());
        return criteriaBuilder.lessThan(root.get(filter.getField()), endDateFilterValue.minusDays(1));
    }

    public Predicate dgte(Filter filter) {
        String value = filter.getValue().toString();
        LocalDateTime startDateTimeFilterValue;
        try {
            // Try parsing as LocalDateTime directly
            startDateTimeFilterValue = LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            // Try parsing as DateTime
            LocalDate startDateFilterValue = LocalDate.parse(filter.getValue().toString());
            return criteriaBuilder.greaterThan(root.get(filter.getField()), startDateFilterValue);
        }
        return criteriaBuilder.greaterThan(root.get(filter.getField()), startDateTimeFilterValue);
    }

    public Predicate dlte(Filter filter) {
        String value = filter.getValue().toString();
        LocalDateTime endDateTimeFilterValue;
        try {
            // Try parsing as LocalDateTime directly
            endDateTimeFilterValue = LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            // Try parsing as DateTime
            LocalDate endDateFilterValue = LocalDate.parse(filter.getValue().toString());
            return criteriaBuilder.lessThan(root.get(filter.getField()), endDateFilterValue.plusDays(1));
        }
        return criteriaBuilder.lessThan(root.get(filter.getField()), endDateTimeFilterValue.plusDays(1));
    }

    public Predicate deq(Filter filter) {
        LocalDate dateFilterValue = LocalDate.parse(filter.getValue().toString());
        LocalDate endDate = dateFilterValue.plusDays(1);
        return criteriaBuilder.between(root.get(filter.getField()), dateFilterValue, endDate);
    }

    public Predicate gt(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        Number numberValue = null;
        if (Number.class.isAssignableFrom(fieldPath.getJavaType())) {
            numberValue = parseNumber(filter.getValue().toString(), fieldPath.getJavaType());
        } else if (fieldPath.getJavaType().equals(LocalDateTime.class) || fieldPath.getJavaType().equals(LocalDate.class)) {
            return dgt(filter);
        }
        return criteriaBuilder.gt(root.get(filter.getField()), numberValue);
    }

    public Predicate lt(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        Number numberValue = null;
        if (Number.class.isAssignableFrom(fieldPath.getJavaType())) {
            numberValue = parseNumber(filter.getValue().toString(), fieldPath.getJavaType());
        } else if (fieldPath.getJavaType().equals(LocalDateTime.class) || fieldPath.getJavaType().equals(LocalDate.class)) {
            return dlt(filter);
        }
        return criteriaBuilder.lt(root.get(filter.getField()), numberValue);
    }

    public Predicate gte(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        Number numberValue = null;
        if (Number.class.isAssignableFrom(fieldPath.getJavaType())) {
            numberValue = parseNumber(filter.getValue().toString(), fieldPath.getJavaType());
        } else if (fieldPath.getJavaType().equals(LocalDateTime.class) || fieldPath.getJavaType().equals(LocalDate.class)) {
            return dgte(filter);
        }
        return criteriaBuilder.ge(root.get(filter.getField()), numberValue);
    }

    public Predicate lte(Filter filter) {
        Path<Object> fieldPath = getFieldPath(filter.getField(), root);
        Number numberValue = null;
        if (Number.class.isAssignableFrom(fieldPath.getJavaType())) {
            numberValue = parseNumber(filter.getValue().toString(), fieldPath.getJavaType());
        } else if (fieldPath.getJavaType().equals(LocalDateTime.class) || fieldPath.getJavaType().equals(LocalDate.class)) {
            return dlte(filter);
        }
        return criteriaBuilder.le(root.get(filter.getField()), numberValue);
    }

    public Map<String, Object> getParamMap(String filter) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(FILTER, filter);
        return paramMap;
    }

}