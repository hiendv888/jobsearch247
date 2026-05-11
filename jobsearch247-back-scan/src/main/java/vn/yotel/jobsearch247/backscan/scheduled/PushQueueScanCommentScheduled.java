package vn.yotel.jobsearch247.backscan.scheduled;

import com.google.common.base.Stopwatch;
import com.google.common.base.Strings;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class PushQueueScanCommentScheduled {
    @Resource FbGroupPostService fbGroupPostService;
    @Resource FbGroupService fbGroupService;
    @Resource SysParamService sysParamService;

    HazelcastInstance hazelcastClient;
    Queue<Long /* fbPostId */> offerScanCommentQueue;
    Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
    Map<Long /* fbPostId */, String /* nodeId|fbAccId|timeMillisPut */> listFbPostIdScanningCmt;
    IMap<Long /* fbPostId */, String /* list fbAccId |timeMillisPut */> listOfferScanCmtPrivate;
    Map<String /* fbGroupId */, FbGroup> mapFbGroupActive;


    @PostConstruct
    public void init() {
        hazelcastClient = null;
        boolean loadSuccess = loadParametersHazelcast();
        if (!loadSuccess) {
            reloadHazelcastParameters();
        }

        Thread t = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                while (true) {
                    try {
                        pushToOfferScanCommentQueue();
                    } catch (HazelcastClientNotActiveException | HazelcastException e) {
                        reloadHazelcastParameters();
                        pushToOfferScanCommentQueue();
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }
                    long minutesForSleep = sysParamService.getAsLong("_MINUTES_DISTANCE_EACH_UPDATE_QUEUE_SCAN_CMT_", 20L);
                    Thread.sleep(minutesForSleep*60000);
                }
            }
        });
//        t.start();
    }

    @SneakyThrows
    void reloadHazelcastParameters() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
            }
            loadSuccess = loadParametersHazelcast();
            if (!loadSuccess) {
                log.error("reload Hz params fail");
                Thread.sleep(5000);
            }
        }
    }

    boolean loadParametersHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                listFbPostIdScanningCmt = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbPostIdScanningCmt");
                listFbPostIdScanningCmt.size();
                offerScanCommentQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueue");
                offerScanCommentQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueuePriority");
                listOfferScanCmtPrivate = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listOfferScanCmtPrivate");
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

//    @Scheduled(cron = "0 0/30 * * * ?")
    public void pushToOfferScanCommentQueue() {
        log.info("PushQueueScanCommentScheduled call pushToOfferScanCommentQueue()");
        try {
            offerScanCommentQueue.clear();
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParameters();
            offerScanCommentQueue.clear();
        }

        mapFbGroupActive = new HashMap<>();
        List<FbGroup> listActive = fbGroupService.getAllActiveGroup();
        for (FbGroup fbGroup : listActive) {
            mapFbGroupActive.put(fbGroup.getFbGroupId(), fbGroup);
        }

        // todo : đặt mỗi mốc 1 queue để phân acc quét
            Stopwatch stopwatchForAll = Stopwatch.createStarted();
            /** các post đăng trong 24h gần đây */
                DateTime dateTime1 = (new DateTime()).minusDays(1);
                int inputHour = 10;
                DateTime lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- post today ---- By last scan > {} hour ---", inputHour);
                Stopwatch stopwatch = Stopwatch.createStarted();
                List<FbGroupPost> lst1 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime1.toDate(), new Date(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst01.size() = {}, time query: {}", lst1.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst1);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

            /** Các post đăng từ 1-2 ngày qua */
                DateTime dateTime2 = (new DateTime()).minusDays(2);
                inputHour = 15;
                lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- yesterday ---- By last scan > {} hour ---", inputHour);
                stopwatch.reset(); stopwatch.start();
                List<FbGroupPost> lst2 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime2.toDate(), dateTime1.toDate(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst12.size() {}, time query: {}", lst2.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst2);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

            /** Các post đăng từ 2-3 ngày qua */
                DateTime dateTime3 = (new DateTime()).minusDays(3);
                inputHour = 18;
                lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- 2-3 day ago ---- By last scan > {} hour ---", inputHour);
                stopwatch.reset(); stopwatch.start();
                List<FbGroupPost> lst3 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime3.toDate(), dateTime2.toDate(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst23.size() {}, time query: {}", lst3.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst3);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

            /** Các post đăng từ 3-4 ngày qua */
                DateTime dateTime4 = (new DateTime()).minusDays(4);
                inputHour = 20;
                lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- 3-4 day ago ---- By last scan > {} hour ---", inputHour);
                stopwatch.reset(); stopwatch.start();
                List<FbGroupPost> lst4 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime4.toDate(), dateTime3.toDate(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst34.size() {}, time query: {}", lst4.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst4);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

            /** Các post đăng từ 4-6 ngày qua */
                DateTime dateTime6 = (new DateTime()).minusDays(6);
                inputHour = 23;
                lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- 4-6 day ago ---- By last scan > {} hour ---", inputHour);
                stopwatch.reset(); stopwatch.start();
                List<FbGroupPost> lst5 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime6.toDate(), dateTime4.toDate(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst46.size() {}, time query: {}", lst5.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst5);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

            /** Các post đăng từ 6-7 ngày qua */
                DateTime dateTime7 = (new DateTime()).minusDays(7);
                inputHour = 23;
                lastTimeScanCmtEnd = (new DateTime()).minusHours(inputHour);
                log.info("-------- 6-7 day ago ---- By last scan > {} hour ---", inputHour);
                stopwatch.reset(); stopwatch.start();
                List<FbGroupPost> lst6 = fbGroupPostService.getListByPostTimeFrameAndLastScanCmtEnd(dateTime7.toDate(), dateTime6.toDate(), lastTimeScanCmtEnd.toDate());
                stopwatch.stop();
                log.debug("     lst67.size() {}, time query: {}", lst6.size(), stopwatch.toString());
                stopwatch.reset(); stopwatch.start();
                putLisPostToQueueScanCmt(lst6);
                stopwatch.stop(); log.info("    time put to queue: {}\n", stopwatch.toString());

                stopwatchForAll.stop();
                log.info("\nTotal time update queue: {}",stopwatchForAll.toString());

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
        if (!Strings.isNullOrEmpty(fbGroupPost.getFbGroupId())) {
            FbGroup fbGroup = mapFbGroupActive.get(fbGroupPost.getFbGroupId());
//            FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupPost.getFbGroupId());
            if (fbGroup == null) {
                return;
            }
            if (fbGroup.getType() == FbGroup.Type.PRIVATE_GROUP.value()) {
                listOfferScanCmtPrivate.put(fbGroupPost.getFbPostId(), fbGroup.getStrListFbAccountIdScan() + "|" + (new Date()).getTime());
            } else {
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
    }
}
