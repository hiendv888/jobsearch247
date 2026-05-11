package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;
import org.joda.time.DateTime;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Data
@Table(name = "rpt_summary_post_daily")
public class RptSummaryPostDaily implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_rpt")
    private Date dateRpt;

    @Column(name = "fb_group_id")
    private String fbGroupId;

    @Column(name = "fb_group_name")
    private String fbGroupName;

    @Column(name = "amount_post")
    private Integer amountPost;

    @Column(name = "amount_post_fb_suggest")
    private Integer amountPostFbSuggest;

    @Column(name = "rate")
    private Integer rate;

    public RptSummaryPostDaily() {
    }

    public static RptSummaryPostDaily createInstanceDefault() {
        RptSummaryPostDaily rpt = new RptSummaryPostDaily();
        rpt.setDateRpt((new DateTime()).withTimeAtStartOfDay().toDate());
        rpt.setFbGroupId("");
        rpt.setFbGroupName("");
        rpt.setAmountPost(0);
        rpt.setAmountPostFbSuggest(0);
        rpt.setRate(0);
        return rpt;
    }
}
