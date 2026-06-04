package com.sms.util;

import com.sms.enums.Operator;
import com.sms.model.Filter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.sms.enums.ResponseCode.ERR_OMS_0101;
import static com.sms.enums.ResponseCode.ERR_OMS_0400;

@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClauseBuilder {
    private List<Filter> filters;
    private CriteriaBuilder criteriaBuilder;
    private Root<Object> root;

    public List<Predicate> getPredicates() throws InvocationTargetException, IllegalAccessException {
        List<Predicate> predicateList = new ArrayList<>();
        Clause clause = new Clause(criteriaBuilder, root);
        for (Filter filter : filters) {
            boolean methodFound = false;
            String methodName = filter.getOperator().getCode();
            for (Method declaredMethod : Clause.class.getDeclaredMethods()) {
                if (declaredMethod.getName().equalsIgnoreCase(methodName)) {
                    predicateList.add((Predicate) declaredMethod.invoke(clause, filter));
                    methodFound = true;
                    break;
                }
            }
            if (!methodFound) {
                throw new IllegalArgumentException(ERR_OMS_0101.getMessage(getParamMap(methodName)));
            }
        }
        return predicateList;
    }

    public Map<String, Object> getParamMap(String operator) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(CommonConstant.OPERATOR, operator);
        return paramMap;
    }

    public static <T> Path<Object> getFieldPath(String key, Root<T> root) {
        Path<Object> fieldPath = null;
        if (key.contains(".")) {
            String[] fields = key.split("\\.");
            for (String field : fields) {
                if (fieldPath == null) {
                    fieldPath = root.get(field);
                } else {
                    fieldPath = fieldPath.get(field);
                }
            }
        } else {
            fieldPath = root.get(key);
        }
        return fieldPath;
    }

    protected static Number parseNumber(String value, Class<?> numberType) {
        if (Integer.class.isAssignableFrom(numberType)) {
            return Integer.parseInt(value);
        } else if (Long.class.isAssignableFrom(numberType)) {
            return Long.parseLong(value);
        } else if (Float.class.isAssignableFrom(numberType)) {
            return Float.parseFloat(value);
        } else if (Double.class.isAssignableFrom(numberType)) {
            return Double.parseDouble(value);
        } else {
            throw new IllegalArgumentException(ERR_OMS_0400.getMessage());
        }
    }

}
