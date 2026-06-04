package com.sms.util;

import org.hibernate.collection.spi.PersistentSet;

import com.sms.model.RequestData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.reflect.FieldUtils;

public class DynamicColumnUtil {

    private DynamicColumnUtil() {
        throw new IllegalStateException("DynamicColumnUtil class invocation");
    }

    public static Map<String, Object> convertToDynamicColumnResponse(Object input,
                                                                     Map<String,
                                                                             List<String>> columns)
            throws IllegalAccessException {
        Map<String, Object> dynamicPropertyMap = new HashMap<>();

        for (Map.Entry<String, List<String>> entry : columns.entrySet()) {
            String columnClassName = entry.getKey();
            List<String> columnFieldList = entry.getValue();
            String[] classNames = columnClassName.split("\\.");
            if (classNames.length == 1) {
                handleSingleColumn(input, columnFieldList, dynamicPropertyMap);
            } else if (classNames.length == 2) {
                handleTwoLevelColumn(columnFieldList, dynamicPropertyMap, classNames[1]);
            } else {
                handleComplexColumn(classNames, dynamicPropertyMap, columnFieldList);
            }
        }
        return dynamicPropertyMap;
    }

    private static void handleSingleColumn(Object input, List<String> columnFieldList,
                                           Map<String, Object> dynamicPropertyMap)
            throws IllegalAccessException {
        for (String singleColumnName : columnFieldList) {
            Object fieldValue = FieldUtils.readField(input, singleColumnName, true);
            dynamicPropertyMap.put(singleColumnName, fieldValue);
        }
    }

    private static void handleTwoLevelColumn(List<String> columnFieldList, Map<String, Object> dynamicPropertyMap,
                                             String className) throws IllegalAccessException {
        Object object = dynamicPropertyMap.get(className);
        if (checkAndAddPersistentSet(object, columnFieldList, dynamicPropertyMap, className)) {
            addKeyValueToDynamicPropertyMap(object, columnFieldList, dynamicPropertyMap, className);
        }
    }

    private static void handleComplexColumn(String[] classNames, Map<String, Object> dynamicPropertyMap,
                                            List<String> columnFieldList) throws IllegalAccessException {
        Object grandParentObject = getGrandParentObject(classNames, dynamicPropertyMap);
        if (grandParentObject instanceof List<?> objects) {
            for (Object object : objects) {
                Map<String, Object> jsonFormatMap = (Map<String, Object>) object;
                Object finalObject = jsonFormatMap.get(classNames[classNames.length - 1]);
                if (checkAndAddPersistentSet(finalObject, columnFieldList, dynamicPropertyMap,
                        classNames[classNames.length - 1])) {
                    addKeyValueToJsonFormatMap(finalObject, columnFieldList,
                            jsonFormatMap, (classNames[classNames.length - 1]));
                }
            }
        } else {
            Map<String, Object> jsonFormatMap = (Map<String, Object>) grandParentObject;
            Object object = ((Map<?, ?>) grandParentObject).get(classNames[classNames.length - 1]);
            if (checkAndAddPersistentSet(object, columnFieldList,
                    dynamicPropertyMap, classNames[classNames.length - 1])) {
                addKeyValueToJsonFormatMap(object, columnFieldList,
                        jsonFormatMap, (classNames[classNames.length - 1]));
            }
        }
    }

    static void addKeyValueToJsonFormatMap(Object object, List<String> columnFieldList,
                                           Map<String, Object> jsonFormatMap, String className)
            throws IllegalAccessException {
        Map<String, Object> persistent = new HashMap<>();
        for (String variable : columnFieldList) {
            persistent.put(variable, FieldUtils.readField(object, variable, true));
        }
        jsonFormatMap.put(className, persistent);
    }

    static void addKeyValueToDynamicPropertyMap(Object object, List<String> columnFieldList,
                                                Map<String, Object> dynamicPropertyMap,
                                                String className) throws IllegalAccessException {
        Map<String, Object> persistent = new HashMap<>();
        for (String variable : columnFieldList) {
            persistent.put(variable, FieldUtils.readField(object, variable, true));
        }
        dynamicPropertyMap.put(className, persistent);
    }

    static boolean checkAndAddPersistentSet(Object object, List<String> columnFieldList,
                                            Map<String, Object> dynamicPropertyMap, String className)
            throws IllegalAccessException {
        if(object == null)
            return false;
        if (object instanceof PersistentSet<?> persistentSet) {
            List<Object> persistentlist = new ArrayList<>(persistentSet.size());
            for (Object object1 : persistentSet) {
                Map<String, Object> persistent = new HashMap<>();
                for (String variable : columnFieldList) {
                    persistent.put(variable, FieldUtils.readField(object1, variable, true));
                }
                persistentlist.add(persistent);
            }
            dynamicPropertyMap.put(className, persistentlist);
            return false;
        }
        return true;
    }

    static Object getGrandParentObject(String[] classNames, Map<String, Object> dynamicPropertyMap) {
        Object grandParentObject = dynamicPropertyMap.get(classNames[1]);
        for (int count = 1; count < classNames.length - 2; count++) {
            if (grandParentObject instanceof PersistentSet<?> persistentSet) {
                final int effectiveCount = count;
                grandParentObject = persistentSet.stream()
                        .map(o -> ((Map<?, ?>) o)
                                .get(classNames[effectiveCount]))
                        .toList();
            } else if (grandParentObject instanceof ArrayList arrayList) {
                List<Object> objectList = new ArrayList<>();
                for (Object item : arrayList) {
                    if (item instanceof Map<?, ?> mapItem) {
                        objectList.add(mapItem.get(classNames[count + 1]));
                    }
                }
                grandParentObject = objectList;
            } else {
                grandParentObject = ((Map<?, ?>) grandParentObject).get(classNames[count]);
            }
        }
        return grandParentObject;
    }



    public static List<String> getRequestDataColumns(RequestData requestData) {
        List<String> picklistColumns = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : requestData.getColumns().entrySet()) {
            picklistColumns.add(entry.getKey());
        }
        return picklistColumns;
    }

}
