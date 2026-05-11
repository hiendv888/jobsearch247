package vn.yotel.jobsearch247.scan_posts.schedule;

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
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
@Slf4j
public class ScanPostScheduled {

    @Resource SysParamService sysParamService;
    @Resource FbGroupService fbGroupService;
    Queue<String /* fbGroupId */> offerScanPostQueue;
    Queue<String /* fbGroupId */> offerScanPostQueuePriority;
    Map<String /* fbGroupId */, String /* nodeId|fbAccId|timeMillisPut */> listFbGroupIdScanningPost;
    IMap<String /* fbGroupId */, String /* list fb_acc_id|timeMillisPut */> listOfferScanPostPrivate;
    @Resource String nodeId;
    HazelcastInstance hazelcastClient;

    Date timeNextCycle = new Date();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    @PostConstruct
    void initParams() {
        hazelcastClient = HazelcastUtil.hazelcastClient();
        boolean loadSuccess = loadParamsHazelcast();
        if (!loadSuccess) {
            reloadHazelcastParameters();
        }
    }

    @SneakyThrows
    void reloadHazelcastParameters() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
//            hazelcastClient.shutdown();
                hazelcastClient = null;
            }
            hazelcastClient = HazelcastUtil.hazelcastClient();
            loadSuccess = loadParamsHazelcast();
            if (!loadSuccess) {
                log.error("reload Hz params fail");
                Thread.sleep(5000);
            }
        }
    }

    boolean loadParamsHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                offerScanPostQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueue");
                offerScanPostQueue.size();
                offerScanPostQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueuePriority");
                listFbGroupIdScanningPost = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbGroupIdScanningPost");
                listOfferScanPostPrivate = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listOfferScanPostPrivate");
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

//    @Scheduled(cron = "0 * * * * ?")
    public void scheduleRunEachMinute() {
        log.info("run scheduled each minute");
        scanPosts();
    }

    private void scanPosts() {
        String nodeIdPushQueueScanPosts = sysParamService.getAsString("_NODE_SCAN_POST_MASTER_", "");
        if (nodeIdPushQueueScanPosts.contains(nodeId)) {
            log.info("ScanPostScheduled run scanPosts()");
            List<FbGroup> fbGroupList = fbGroupService.getAllGroupAbleScanPost();
            log.debug("fbGroupList.size() " + fbGroupList.size());
            for (FbGroup fbGroup : fbGroupList) {
                try {
                    checkAndPushToQueue(fbGroup);
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadHazelcastParameters();
                    checkAndPushToQueue(fbGroup);
                } catch (Throwable t) {
                    log.error("{}", t);
                }
            }
                log.info("offerScanPostQueuePriority.size() = {}", offerScanPostQueuePriority.size());
                log.info("offerScanPostQueue.size() = {}", offerScanPostQueue.size());
        }
    }

    @SneakyThrows
    void checkAndPushToQueue(FbGroup fbGroup) {
        if (fbGroup.getType() == FbGroup.Type.PRIVATE_GROUP.value()) {
            if (!listOfferScanPostPrivate.keySet().contains(fbGroup.getFbGroupId())){
                listOfferScanPostPrivate.put(fbGroup.getFbGroupId(), fbGroup.getStrListFbAccountIdScan()+"|"+(new Date()).getTime());
            }
        } else {
            if (!listFbGroupIdScanningPost.containsKey(fbGroup.getFbGroupId())
                    && !offerScanPostQueuePriority.contains(fbGroup.getFbGroupId())
                    && !offerScanPostQueue.contains(fbGroup.getFbGroupId())
            ) {
                if (fbGroup.getLastTimeScanPosts() == null) {
                    offerScanPostQueuePriority.offer(fbGroup.getFbGroupId());
                } else {
                    offerScanPostQueue.offer(fbGroup.getFbGroupId());
                }
            }
        }
    }

    private void setTimeNextCycle() {
        Random rand = new Random();
        int rand_int1 = rand.nextInt(5);
        int minPlusMinute = 240;
        Integer minuteSleepScan = (sysParamService.getAsLong("_MINUTE_SLEEP_SCAN_", 120l)).intValue();
        timeNextCycle = (new DateTime().plusMinutes(minuteSleepScan + rand_int1)).toDate();
        log.info("Next cycle scan posts start by time: " + sdf.format(timeNextCycle));
    }
}
