package vn.yotel.jobsearch247.cms.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;

@Data
public class PartnerBase implements Serializable {
    private BigInteger partnerId;

    private String name;

    private BigDecimal finish;

    private BigDecimal notFinish;

    private BigDecimal fail;

}
