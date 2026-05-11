package vn.yotel.jobsearch247.backscan.scheduled;

import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.NodeScan;
import vn.yotel.jobsearch247.core.service.NodeScanService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.jobsearch247.core.util.TelegramNotifierUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class WarningScheduled {
    @Resource String nodeId;
    @Resource NodeScanService nodeScanService;
    IMap<String, String> listNodeRunning;
    IMap<String, String> nodeMasterMap;
    HazelcastInstance hazelcastClient = null;

    @PostConstruct
    void init() {
        loadHzParams();

        Thread t = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                while (true) {
                    try {
                        runEach30s();
                    } catch (HazelcastClientNotActiveException | HazelcastException e) {
                        reloadHzParams();
                        runEach30s();
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }
                    Thread.sleep(30000);
                }
            }
        });
        t.start();
    }

    boolean loadHzParams() {
        if (hazelcastClient == null) {
            hazelcastClient = HazelcastUtil.hazelcastClient();
        }
        try {
            listNodeRunning = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listNodeRunning");
            listNodeRunning.size();
            nodeMasterMap = hazelcastClient.getMap(Constants.HzKey.PREFIX+"nodeMaster");
            return true;
        } catch (Throwable t) {
            log.error("{}", t);
            return false;
        }
    }

    @SneakyThrows
    void reloadHzParams() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
            }
            loadSuccess = loadHzParams();
            if (!loadSuccess) {
                log.error("reload Hz param fail!");
                Thread.sleep(3000);
            }
        }
    }

//    @Scheduled(cron = "0/30 * * * * ?")
    public void runEach30s() {
        try {
            listNodeRunning.put(nodeId, nodeId, 1, TimeUnit.MINUTES);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHzParams();
            listNodeRunning.put(nodeId, nodeId, 1, TimeUnit.MINUTES);
        }
    }

    @Scheduled(cron = "0 0/15 * * * ?")
    void runEach15m() {
        try {
            log.debug("runEach15m");
            if (nodeMasterMap.size() == 0) {
                checkNodeDie();
            }
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHzParams();
            if (nodeMasterMap.size() == 0) {
                checkNodeDie();
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    void checkNodeDie() {
        log.debug("run check node die");
        List<NodeScan> listNodeActive = nodeScanService.getNodeScanActiveList();
        boolean detectNodeDie = false;
        String message = "\uD83D\uDC25 Phát hiện node die: ";
        for (NodeScan nodeScan : listNodeActive) {
            if (!listNodeRunning.keySet().contains(nodeScan.getNodeId())) {
                detectNodeDie = true;
                message += nodeScan.getNodeId()+", ";
            }
        }
        if (detectNodeDie) {
            TelegramNotifierUtils.Bot02.sendMessageText(message);
        }
    }
}
