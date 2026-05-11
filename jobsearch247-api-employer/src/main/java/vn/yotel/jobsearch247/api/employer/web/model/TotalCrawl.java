package vn.yotel.jobsearch247.api.employer.web.model;

import lombok.Data;

import java.math.BigInteger;
import java.util.Date;

@Data
public class TotalCrawl {
    private BigInteger sevenDayAgoTotal;
    private BigInteger thirtyDayAgoTotal;
    private Date atTime;
}
