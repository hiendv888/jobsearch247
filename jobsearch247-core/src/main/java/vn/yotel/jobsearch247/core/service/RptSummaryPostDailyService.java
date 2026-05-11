package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.RptSummaryPostDaily;

import java.util.Date;
import java.util.List;

public interface RptSummaryPostDailyService extends GenericBo<RptSummaryPostDaily, Long> {

    void doSummaryPostYesterday();

    void reSummaryPostYesterday();

    void doSummaryPostsToday();

    void doSummaryPostsTodayForGroup(String fbGroupId);

    Page<RptSummaryPostDaily> getPageByDateRpt(Date fromDateRpt, Date toDateRpt, Pageable pageable);
}
