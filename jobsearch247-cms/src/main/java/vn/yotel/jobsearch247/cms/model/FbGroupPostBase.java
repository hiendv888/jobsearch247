package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.Date;

@Data
public class FbGroupPostBase implements Serializable {
    private BigInteger id;

    private String fbGroupName;

    private Timestamp fbPostCreatedDate;

    private String postAuthor;

    private String postAuthorUrl;

    private String postLink;

    private Integer statusScanCmt;

    private Integer status;

    private String jobTags;

    private String locationTags;

    private String orgTags;

    private String salaryTags;

    private Long jobId;

    private Integer locationId;

    private String jobName;

    private String locationName;

    private String postContentSegment;

    private Integer statusSystemCheckPartner;

    private Integer statusDivisionPartner;

    private Integer statusDataProcessOfPartner;

    private String fbGroupId;

    private Timestamp lastTimeScanCmt;

    private BigInteger fbPostId;
}
