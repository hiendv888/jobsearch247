package vn.yotel.jobsearch247.core.model;

import lombok.Data;

@Data
public class ResponseData {
    private String status;
    private Object data;

    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";
    public static final String PENDING = "PENDING";
    public static final String ERROR_DATA_EXIST = "ERROR_DATA_EXIST";
}
