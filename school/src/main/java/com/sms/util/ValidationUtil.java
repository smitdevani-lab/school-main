package com.sms.util;

import com.sms.model.Filter;
import com.sms.model.RequestData;
import com.sms.model.Sort;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.sms.enums.ResponseCode.ERR_OMS_0103;
import static com.sms.util.CommonConstant.*;

// public interface ValidationUtil extends CommonUtil, LoggingUtil {
public interface ValidationUtil {

    default Boolean validateFetchRequestData(RequestData requestData) {
        if (requestData == null) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put(TYPE, REQUEST_DATA);
            throw new IllegalArgumentException(ERR_OMS_0103.getMessage(paramMap));
        }

        validateSorting(requestData);
        validatePagination(requestData);
        validateFilter(requestData);
        return true;
    }

    private void validatePagination(RequestData requestData) {
        Map<String, Integer> pagination = requestData.getPagination();
        if (pagination != null &&
                (pagination.getOrDefault(START_INDEX, null) == null
                        || pagination.getOrDefault(LIMIT, null) == null)) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put(TYPE, PAGINATION);
            throw new IllegalArgumentException(ERR_OMS_0103.getMessage(paramMap));
        }
    }

    private void validateSorting(RequestData requestData) {
        List<Sort> sortList = requestData.getSort();
        Map<String, Object> paramMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(sortList)) {
            sortList.forEach(sort -> {
                if (StringUtils.isBlank(sort.getField()) || sort.getValue() == null) {
                    paramMap.put(TYPE, SORT);
                    throw new IllegalArgumentException(ERR_OMS_0103.getMessage(paramMap));
                }
            });
        }
    }

    private void validateFilter(RequestData requestData) {
        List<Filter> filterList = requestData.getFilter();

        Map<String, Object> paramMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(filterList)) {
            filterList.forEach(filter -> {
                if (StringUtils.isBlank(filter.getField()) || filter.getValue() == null) {
                    paramMap.put(TYPE, FILTER);
                    throw new IllegalArgumentException(ERR_OMS_0103.getMessage(paramMap));
                }
            });
        }
    }

}
