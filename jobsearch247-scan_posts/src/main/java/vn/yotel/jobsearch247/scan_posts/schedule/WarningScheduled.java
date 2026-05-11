package vn.yotel.jobsearch247.scan_posts.schedule;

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
    HazelcastInstance hazelcastClient;
    IMap<String, String> listAccRunningThisNode;
    IMap<String, String> nodeMasterMap;
    IMap<String, String> listNodeRunning;

    @PostConstruct
    void init() {
        hazelcastClient = HazelcastUtil.hazelcastClient();
        loadHazelcastParameters();

        Thread t = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                while (true) {
                    try {
                        pushInfoNodeRunning();
                    } catch (HazelcastClientNotActiveException | HazelcastException e) {
                        reloadHazelcastParameters();
                        pushInfoNodeRunning();
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }
                    Thread.sleep(30000);
                }
            }
        });
        t.start();
    }

    @SneakyThrows
    private void reloadHazelcastParameters() {
        boolean reloadSuccess = false;
        while (!reloadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
//                hazelcastClient.shutdown();
//                log.debug("hazelcastClient shutdown");
            }
            hazelcastClient = HazelcastUtil.hazelcastClient();
            reloadSuccess = loadHazelcastParameters();

            if (!reloadSuccess) {
                log.error("reconnect hazelcast fail!");
                Thread.sleep(5000);
            }
        }
    }

    private boolean loadHazelcastParameters() {
        try {
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                listAccRunningThisNode = hazelcastClient.getMap(Constants.HzKey.PREFIX+"listAccRunningNode"+ nodeId);
                listAccRunningThisNode.size();
                nodeMasterMap = hazelcastClient.getMap(Constants.HzKey.PREFIX+"nodeMaster");
                listNodeRunning = hazelcastClient.getMap(Constants.HzKey.PREFIX+"listNodeRunning");
                return true;
            } else {
                if (hazelcastClient == null) {
                    log.debug("loadHazelcastParameters(), hazelcastClient == null");
                } else if (!hazelcastClient.getLifecycleService().isRunning()) {
                    log.debug("loadHazelcastParameters(), !hazelcastClient.getLifecycleService().isRunning()");
                } else {
                    log.debug("loadHazelcastParameters(), error");
                }
                return false;
            }
        } catch (Throwable t) {
            log.error("{}", t);
            return false;
        }
    }

    void pushInfoNodeRunning() {
        listNodeRunning.put(nodeId, nodeId, 2, TimeUnit.MINUTES);
        if ((nodeMasterMap.size() > 0 && nodeMasterMap.get("nodeMaster").equals(nodeId)) || nodeMasterMap.size() == 0) {
            nodeMasterMap.put("nodeMaster", nodeId, 2, TimeUnit.MINUTES);
        }
    }

    @Scheduled(cron = "0/30 * * * * ?")
    void runEach30s() {
        if (listNodeRunning.get(nodeId) == null) {
            listNodeRunning.put(nodeId, nodeId, 2, TimeUnit.MINUTES);
            Thread t = new Thread(new Runnable() {
                @SneakyThrows
                @Override
                public void run() {
                    while (true) {
                        try {
                            pushInfoNodeRunning();
                        } catch (HazelcastClientNotActiveException | HazelcastException e) {
                            reloadHazelcastParameters();
                            pushInfoNodeRunning();
                        } catch (Throwable t) {
                            log.error("{}", t);
                        }
                        Thread.sleep(30000);
                    }
                }
            });
            t.start();
        }
    }

    @Scheduled(cron = "0 0/15 * * * ?")
    void runEach15m() {
        try {
            checkAmountAccRunning();
            log.debug("runEach15m");
            if ((nodeMasterMap.size() > 0 && nodeMasterMap.get("nodeMaster").equals(nodeId)) || nodeMasterMap.size() == 0) {
                checkNodeDie();
            }
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParameters();
            checkAmountAccRunning();
            if ((nodeMasterMap.size() > 0 && nodeMasterMap.get("nodeMaster").equals(nodeId)) || nodeMasterMap.size() == 0) {
                checkNodeDie();
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    void checkAmountAccRunning() {
        log.debug("run check acc running");
        if (listAccRunningThisNode.size() == 0) {
            TelegramNotifierUtils.Bot02.sendMessageText("\uD83D\uDC25 node "+ nodeId + " đang không thấy quét post");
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
