package com.autoloan.model;
import lombok.Data;
import java.util.List;
@Data
public class ErrorResponse {
    private String type;
    private String title;
    private Integer status;
    private String detail;
    private String instance;
    private String traceId;
    private String timestamp;
    private List<ErrorDetail> errors;
    @Data
    public static class ErrorDetail {
        private String value;
        private String description;
    }
}