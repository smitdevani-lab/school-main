package com.sms.enums;

public enum Operator {
    in("in", "IN"),
    eq("eq","EQUALS"),
    ne("ne","NOT_EQUALS"),
    sw("sw","STARTS_WITH"),
    ew("ew","ENDS_WITH"),
    co("co","CONTAINS"),
    nco("nco","NOT_CONTAINS"),
    gt("gt","GREATER_THAN"),
    lt("lt","LESS_THAN"),
    gte("gte","GREATER_THAN_OR_EQUAL"),
    lte("lte","LESS_THAN_OR_EQUAL"),
    jeq("jeq","JSONB_EQUALS"),
    jne("jne","JSONB_NOT_EQUALS"),
    jsw("jsw","JSONB_STARTS_WITH"),
    jew("jew","JSONB_ENDS_WITH"),
    jco("jco","JSONB_CONTAINS"),
    jnco("jnco","JSONB_NOT_CONTAINS"),
    jgt("jgt","JSONB_GREATER_THAN"),
    jlt("jlt","JSONB_LESS_THAN"),
    jgte("jgte","JSONB_GREATER_THAN_OR_EQUAL"),
    jlte("jlte","JSONB_LESS_THAN_OR_EQUAL"),
    jin("jin", "JSON_IN");

    private final String code;
    private final String description;

    Operator(String key, String value) {
        this.code = key;
        this.description = value;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
