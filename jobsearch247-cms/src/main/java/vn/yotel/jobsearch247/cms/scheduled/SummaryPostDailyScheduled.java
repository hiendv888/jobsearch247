package vn.yotel.jobsearch247.cms.scheduled;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.service.RptSummaryPostDailyService;

import javax.annotation.Resource;

@Component
@Slf4j
public class SummaryPostDailyScheduled {
    /**
     * Schedule tổng hợp, thống kê dữ liệu lượng post hàng ngày
     * */

    @Resource
    RptSummaryPostDailyService rptSummaryPostDailyService;

//    @Scheduled(cron = "0 0 4 * * ?")
    public void summaryPostYesterday() {
        rptSummaryPostDailyService.doSummaryPostYesterday();
    }
}
