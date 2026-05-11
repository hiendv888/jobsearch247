package vn.yotel.jobsearch247.core.model;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ServicePackageModel {
    private Long id;
    private Integer locationId;
    private String locationName;
    private List<ServicePackageItem> servicePackageItems;
    private Integer status;
    private Date createdTime;
}
