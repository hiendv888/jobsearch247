package vn.yotel.jobsearch247.scan_posts.schedule;


import org.joda.time.DateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.jpa.ScanPostHistory;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.ScanPostHistoryService;
import vn.yotel.jobsearch247.core.util.TelegramNotifierUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
public class CheckThreadScanPostNotRunAndNotifySchedule {
    @Resource
    private ScanPostHistoryService scanPostHistoryService;

    @Resource
    private FbAccountScanService fbAccountScanService;

//    @Scheduled(cron = "0 0 * * * ?")
    public void checkThreadScanPostNotRunAndNotify() {
        int amountAmountLastMinute = 245;
        List<FbAccountScan> listActive = fbAccountScanService.getAllAccountActive();
        List<FbAccountScan> listForNotifyNotRun = new ArrayList<>();
        DateTime dateTime = new DateTime();
        dateTime = dateTime.minusMinutes(amountAmountLastMinute);
        for (FbAccountScan fbAccountScan : listActive) {
            ScanPostHistory checkFromDb = scanPostHistoryService.getLastHistoryByFbAccountIdAndDate(fbAccountScan.getFbAccountId().toString(), dateTime.toDate());
            if (checkFromDb == null) {
                listForNotifyNotRun.add(fbAccountScan);
            }
        }
        if (listForNotifyNotRun.size() > 0) {
            String message = "\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25\n";
            message += "Không thấy lịch sử quét posts trong "+ amountAmountLastMinute +" phút gần đây của tài khoản:\n";
            for (FbAccountScan fbAccountScan : listForNotifyNotRun) {
                message += fbAccountScan.getFbAccountId() + " - " + fbAccountScan.getFbUserName() + "\n";
            }
            TelegramNotifierUtils.Bot01.sendMessageText(message);
        }
    }
}
