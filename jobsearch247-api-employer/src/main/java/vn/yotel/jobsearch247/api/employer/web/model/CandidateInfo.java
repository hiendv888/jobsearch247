package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class CandidateInfo {
    private BigInteger id;

    private String fullName;

    private Integer gender;

    private String phoneNumber;

    private String fbUid;

    private BigInteger candidateId;

    private String info;

    private String jobName;

    private BigInteger jobId;

    private String provinceName;

    private Integer provinceId;

    private String districtName;

    private Integer districtId;

    private String salary;

    private String fbLink;

    private String avatarLink;

    private boolean isSaved;

    private Timestamp createdTime;
}
