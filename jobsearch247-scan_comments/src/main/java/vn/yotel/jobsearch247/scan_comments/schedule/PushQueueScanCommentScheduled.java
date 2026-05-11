package vn.yotel.jobsearch247.scan_comments.schedule;

import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Queue;

@Component
@Slf4j
public class PushQueueScanCommentScheduled {
    @Resource FbGroupPostService fbGroupPostService;
//    @Resource Queue<Long /* fbPostId */> offerScanCommentQueue;
//    @Resource Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
    @Resource SysParamService sysParamService;
    @Resource String nodeId;

    HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();
    Queue<Long /* fbPostId */> offerScanCommentQueue;
    Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
    Map<Long /* fbPostId */, String /* nodeId|fbAccId|timeMillisPut */> listFbPostIdScanningCmt;

    @PostConstruct
    public void init() {
        try {
            loadParametersHazelcast();
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParameters();
        }
    }

    void reloadHazelcastParameters() {
        if (hazelcastClient != null) {
//            hazelcastClient.shutdown();
            hazelcastClient = null;
        }
        hazelcastClient = HazelcastUtil.hazelcastClient();
        loadParametersHazelcast();
    }

    void loadParametersHazelcast() {
        if (hazelcastClient == null) {
            hazelcastClient = HazelcastUtil.hazelcastClient();
        }
        if(hazelcastClient != null  && hazelcastClient.getLifecycleService().isRunning()) {
            listFbPostIdScanningCmt = hazelcastClient.getMap(Constants.HzKey.PREFIX+"listFbPostIdScanningCmt");
            offerScanCommentQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX+"offerScanCommentQueue");
            offerScanCommentQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX+"offerScanCommentQueuePriority");
        }
    }

//    @Scheduled(cron = "0/60 * * * * ?")
    public void pushToOfferScanCommentQueue() {
        log.info("PushQueueScanCommentScheduled call pushToOfferScanCommentQueue()");
        String nodeIdPushQueueScanCmt = sysParamService.getAsString("_NODE_SCAN_COMMENT_MASTER_", "");
        log.info("Node scan cmt master: {}", nodeIdPushQueueScanCmt);
        log.info("this node {}", nodeId);
        if (nodeIdPushQueueScanCmt.contains(nodeId)) {
            log.debug("this node is master");
            /** các post đăng trong 24h gần đây */
                DateTime dateTime1 = (new DateTime()).minusDays(1);
                DateTime lastTimeScanCmtEnd = (new DateTime()).minusHours(2);
                List<FbGroupPost> lst1 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime1.toDate(), new Date(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst1);

            /** Các post đăng từ 1-2 ngày qua */
                DateTime dateTime2 = (new DateTime()).minusDays(2);
                lastTimeScanCmtEnd = (new DateTime()).minusHours(4);
                List<FbGroupPost> lst2 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime2.toDate(), dateTime1.toDate(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst2);

            /** Các post đăng từ 2-3 ngày qua */
                DateTime dateTime3 = (new DateTime()).minusDays(3);
                lastTimeScanCmtEnd = (new DateTime()).minusHours(6);
                List<FbGroupPost> lst3 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime3.toDate(), dateTime2.toDate(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst3);

            /** Các post đăng từ 3-4 ngày qua */
                DateTime dateTime4 = (new DateTime()).minusDays(4);
                lastTimeScanCmtEnd = (new DateTime()).minusHours(8);
                List<FbGroupPost> lst4 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime4.toDate(), dateTime3.toDate(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst4);

            /** Các post đăng từ 4-6 ngày qua */
                DateTime dateTime6 = (new DateTime()).minusDays(6);
                lastTimeScanCmtEnd = (new DateTime()).minusHours(12);
                List<FbGroupPost> lst5 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime6.toDate(), dateTime4.toDate(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst5);

            /** Các post đăng từ 6-7 ngày qua */
                DateTime dateTime7 = (new DateTime()).minusDays(7);
                lastTimeScanCmtEnd = (new DateTime()).minusHours(23);
                List<FbGroupPost> lst6 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime7.toDate(), dateTime6.toDate(), lastTimeScanCmtEnd.toDate());
                putLisPostToQueueScanCmt(lst6);

//            List<FbGroupPost> ableScanCmtList = fbGroupPostService.getAllAbleScanComment();
//            log.debug("ableScanCmtList.size {}", ableScanCmtList.size());
//            for (FbGroupPost fbGroupPost : ableScanCmtList) {
//                try {
//                    checkAndPushToQueue(fbGroupPost);
//                } catch (HazelcastClientNotActiveException | HazelcastException e) {
//                    reloadHazelcastParameters();
//                    checkAndPushToQueue(fbGroupPost);
//                } catch (Throwable t) {
//                    log.error("{}", t);
//                }
//            }
            log.info("offerScanCommentQueuePriority size = {}", offerScanCommentQueuePriority.size());
            log.info("offerScanCommentQueue size = {}", offerScanCommentQueue.size());
        }
    }

    void putLisPostToQueueScanCmt(List<FbGroupPost> ableScanCmtList) {
        for (FbGroupPost fbGroupPost : ableScanCmtList) {
            try {
                checkAndPushToQueue(fbGroupPost);
            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                reloadHazelcastParameters();
                checkAndPushToQueue(fbGroupPost);
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
    }

    @SneakyThrows
    void checkAndPushToQueue(FbGroupPost fbGroupPost) {
        if (!listFbPostIdScanningCmt.containsKey(fbGroupPost.getFbPostId())
                && !offerScanCommentQueuePriority.contains(fbGroupPost.getFbPostId())
                && !offerScanCommentQueue.contains(fbGroupPost.getFbPostId())
        ) {
            if (fbGroupPost.getLastTimeScanCmt() == null) {
                offerScanCommentQueuePriority.offer(fbGroupPost.getFbPostId());
            } else {
                offerScanCommentQueue.offer(fbGroupPost.getFbPostId());
            }
        }
    }
}
