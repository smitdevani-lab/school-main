package com.sms.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {

    private ResponseData data;

    private String status;

    private String message;

    private List<Error> errors;

    public Response addError(Error error){
        if(this.errors == null)
            this.errors = new ArrayList<>();

        this.errors.add(error);
        return this;
    }

    public Response addAllErrors(List<Error> errors){
        if(this.errors == null)
            this.errors = new ArrayList<>();

        this.errors.addAll(errors);
        return this;
    }

}
