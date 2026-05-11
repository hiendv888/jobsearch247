package vn.yotel.jobsearch247.scan_comments.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.scan_comments.service.ManageThreadScanCmtService;

import javax.annotation.Resource;

@Component
@Slf4j
public class MangeThreadScanCmtScheduled {

    @Resource ManageThreadScanCmtService manageThreadScanCmtService;

    @Scheduled(cron = "0 * * * * ?")
    void runEachMinute() {
        log.debug("MangeThreadScanCmtScheduled, runEachMinute()");
        checkAndOnOffThreadScanCmt();
    }

    void checkAndOnOffThreadScanCmt() {
        manageThreadScanCmtService.checkAndOnOffThreadScanCmt();
    }
}
