package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import java.io.Serializable;
import java.security.Timestamp;
import java.util.Date;

@Data
public class CandidateJobView implements Serializable {

    private Long id;

    private String fullName;

    private Integer gender;

    private String phoneNumber;

    private Integer salaryRange;

    private String jobName;

    private String locationName;

    private Date createdTime;

    public CandidateJobView() {
    }
}
