package vn.yotel.jobsearch247.core.model;

import lombok.Data;

@Data
public class ServicePackageDurationType {
    private String name;
    private Integer number;
    private String unit;
    private Integer hours;
    private boolean isDefault;
}
