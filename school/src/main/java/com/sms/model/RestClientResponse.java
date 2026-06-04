package com.sms.model;

import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;

@Getter
@Builder
public class RestClientResponse<R> {
    private HttpHeaders httpHeaders;
    private HttpStatusCode httpStatusCode;
    private R body;
    private boolean isError;
    private String errorMessage;
}
