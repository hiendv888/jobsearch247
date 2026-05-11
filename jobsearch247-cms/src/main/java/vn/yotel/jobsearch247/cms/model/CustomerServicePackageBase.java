package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class CustomerServicePackageBase {

    private BigInteger id;

    private BigInteger userId;

    private String fullName;

    private String phoneNumber;

    private String locationName;

    private Timestamp lastRegister;

    private Timestamp expiredTime;

    private String status;

    public CustomerServicePackageBase () {

    }
}
