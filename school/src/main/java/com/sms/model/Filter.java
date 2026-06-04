package com.sms.model;

import com.sms.enums.FilterConditionEnum;
import com.sms.enums.Operator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Filter {
    private String field;
    private Operator operator;
    private Object value;
    private FilterConditionEnum condition;
}
