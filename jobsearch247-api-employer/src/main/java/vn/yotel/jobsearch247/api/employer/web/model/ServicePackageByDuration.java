package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;
import vn.yotel.jobsearch247.core.model.ServicePackageItem;

import java.util.List;

@Data
public class ServicePackageByDuration {
    private Integer duration;
    List<ServicePackageItem> servicePackageItems;
}