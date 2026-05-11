package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResponseData implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer returnCode;

    private String result;

    String data;

}
