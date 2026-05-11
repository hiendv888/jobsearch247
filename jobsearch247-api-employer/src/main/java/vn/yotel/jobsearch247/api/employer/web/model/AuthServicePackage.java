package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;

import java.math.BigInteger;

@Data
public class AuthServicePackage {
    private BigInteger servicePackageId;
    private String servicePackageCode;
    private Integer locationId;
    private String locationName;
    private boolean isActive;
}
