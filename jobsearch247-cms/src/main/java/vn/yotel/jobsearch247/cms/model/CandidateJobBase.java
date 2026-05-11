package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class CandidateJobBase implements Serializable {

    private Long id;

    private String fbName;

    private String fbUid;

    private BigInteger jobId;

    private Integer locationId;

    private String jobName;

    private String locationName;

    private String fbUrl; // đường dẫn đến comment của người đăng và comment của candidate.

    private String fbPostId;

    private Timestamp createdTime;

    private Integer status;

    private Integer foundFrom;

    public CandidateJobBase() {

    }
}
