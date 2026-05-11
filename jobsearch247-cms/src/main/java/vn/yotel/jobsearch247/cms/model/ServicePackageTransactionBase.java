package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class ServicePackageTransactionBase {
    private BigInteger id;

    private String servicePackageCode;

    private String phoneNumber;

    private Timestamp createdTime;

    private Integer servicePackageCost;

    private String locationName;


}
