package com.sms.util;

import lombok.Data;

import static com.sms.util.CommonConstant.*;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.sms.model.RequestData;


@Data
public class PageableUtil {
    private PageableUtil(){
        throw new IllegalStateException("PageableUtil class invocation");
    }
    public static Pageable preparePageable(RequestData requestData) {

        return requestData.getPagination() == null ?
                PageRequest.of(CommonConstant.DEFAULT_PAGE_INDEX_VALUE, CommonConstant.DEFAULT_SIZE_LIMIT_VALUE):
                PageRequest.of(
                        requestData.getPagination().getOrDefault(START_INDEX, DEFAULT_PAGE_INDEX_VALUE),
                        requestData.getPagination().getOrDefault(LIMIT, DEFAULT_SIZE_LIMIT_VALUE));
    }



}

