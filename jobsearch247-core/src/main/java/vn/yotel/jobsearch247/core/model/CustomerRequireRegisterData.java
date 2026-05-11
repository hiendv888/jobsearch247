package vn.yotel.jobsearch247.core.model;

import lombok.Data;

@Data
public class CustomerRequireRegisterData {
    private Long servicePackageId;
    private String servicePackageCode;
    private Integer locationId;
    private String locationName;
    private Integer duration;
    private Integer price;
    private Integer payment;
}