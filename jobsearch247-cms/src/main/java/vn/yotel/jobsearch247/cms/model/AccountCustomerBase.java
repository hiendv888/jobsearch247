package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class AccountCustomerBase implements Serializable {

    private BigInteger id;

    private BigInteger userId;

    private String fullName;

    private String phoneNumber;

    private String locationName;

    private String email;

    private String accountType;

    private Timestamp createdDate;

    private Byte status;

    public AccountCustomerBase() {

    }
}
