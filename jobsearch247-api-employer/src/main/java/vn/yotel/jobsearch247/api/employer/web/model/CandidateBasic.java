package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;

import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class CandidateBasic {
    private BigInteger id;

    private String fullName;

    private Integer gender;

    private String phoneNumber;

    private String fbUid;

    private BigInteger candidateId;

    private String jobName;

    private BigInteger jobId;

    private String locationName;

    private Integer locationId;

    private String info;

    private String salary;

    private String fbLink;

    private String avatarLink;

    private boolean isSaved;

    private Timestamp createdTime;
}
