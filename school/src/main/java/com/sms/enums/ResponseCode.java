package com.sms.enums;

import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.openide.util.MapFormat;

import java.util.Map;

@AllArgsConstructor
@Getter
public enum ResponseCode {
    /**
     * SUCCESS CODE
     */
    SUCCESS("200", "Success"),
    /**
     * ERROR CODES: DATABASE
     */

    ERR_OMS_0001("ERR-OMS-0001", "Failed to save, {type} {id} is already exists."),

    ERR_OMS_0002("ERR-OMS-0002", "Record does not exist for given {type} {id}"),

    ERR_OMS_0003("ERR-OMS-0003", "Record already exist for given {type} {id}"),

    ERR_OMS_0004("ERR-OMS-0004", "Record failed to save, {type} {id}."),

    /**
     * ERROR CODES: CUSTOM
     */

    ERR_OMS_0100("ERR-OMS-0100", "Unsupported field type for filter {filter}"),

    ERR_OMS_0101("ERR-OMS-0101", "No matching operator found for {operator}"),

    ERR_OMS_0102("ERR-OMS-0102", "Invalid {type} status operation {status}"),

    ERR_OMS_0103("ERR-OMS-0103", "Requested data for {type} field is null or empty"),

    /**
     * ERROR CODES: Request
     */

    ERR_OMS_0400("ERR-OMS-0400", "Invalid Request"),

    ERR_OMS_0401("ERR-OMS-0401", "Authentication: Token expired"),

    ERR_OMS_0403("ERR-OMS-0403", "Authorization: Role does not have access to perform operation"),

    ERR_OMS_0404("ERR-OMS-0404", "Record not found"),

    ERR_OMS_0409("ERR-OMS-0409", "Requested operation can not be perform on record because of " +
            "it's current state"),

    ERR_OMS_0417("ERR-OMS-0417", "Expectation failed on provided header parameters"),

    ERR_OMS_0422("ERR-OMS-0422", "Unable to process given request"),

    ERR_OMS_0500("ERR-OMS-0500", "Internal Server Error");


    private final String status;
    private final String message;

    public String getMessage(@Nullable Map<String, Object> param) {
        return MapFormat.format(this.message, param);
    }
}
