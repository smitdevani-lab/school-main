package com.sms.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestData {
    private Map<String, Integer> pagination;
    private List<Sort> sort;
    private List<Filter> filter = new ArrayList<>();
    private LinkedHashMap<String, List<String>> columns = new LinkedHashMap<>();
}