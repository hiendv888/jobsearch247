package vn.yotel.jobsearch247.cms.model;

import lombok.Data;
import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;

@Data
public class PartnerFGPBase implements Serializable {
    private BigInteger id;

    private BigInteger adminId;

    private String adminName;

    private BigInteger partnerId;

    private String partnerName;

    private BigInteger fbGroupPostId;

    private BigInteger candidateJobId;

    private Integer type;

    private Integer status;

    private Timestamp createdDate;

    private BigInteger fbPostId;

}
