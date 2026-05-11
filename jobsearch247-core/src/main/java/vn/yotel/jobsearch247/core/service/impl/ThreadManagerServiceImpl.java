package vn.yotel.jobsearch247.core.service.impl;

import com.google.common.base.Strings;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.ThreadManagerService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.thread.ManageableThread;
import vn.yotel.thread.ThreadManager;
import vn.yotel.thread.domain.ThreadConfig;
import vn.yotel.thread.domain.ThreadConfigs;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service(value = "threadManagerService")
@Slf4j
public class ThreadManagerServiceImpl  implements ThreadManagerService {

    @Resource
    ThreadManager threadManager;

    @Resource
    FbAccountScanService fbAccountScanService;

    HazelcastInstance hazelcastClient = null;

    @SneakyThrows
    void reloadHazelcastParams() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
            }
            hazelcastClient = HazelcastUtil.hazelcastClient();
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
                Map listFbPostIdScanningCmt = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbPostIdScanningCmt");
                listFbPostIdScanningCmt.size();
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

    @PostConstruct
    void  init() {
        loadParametersHazelcast();
    }

    @Override
    public boolean enableThreadScanPostByAccount(String fbAccountId) {
        log.info("Enable thread scan post by account " + fbAccountId);
        boolean isExistThreadByAccount = false;

        Collection<ManageableThread> collect = threadManager.getThreadList().values();
        List<ManageableThread> list = new ArrayList<ManageableThread>(collect);
        for (ManageableThread manageableThread : list) {
            if (manageableThread.getId().contains(fbAccountId)) {
                threadManager.startThread(manageableThread.getId());
                isExistThreadByAccount = true;
                break;
            }
        }

        if (!isExistThreadByAccount) {
            FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(Long.valueOf(fbAccountId));
            if (fbAccountScan != null) {
                String threadId = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
                String threadName = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
                String className = "vn.yotel.jobsearch247.scan_posts.thread.ProcessScanPostsByFbAccountScan";
                boolean autoStart = true;
                int delayTime = 30;

                JSONObject params = new JSONObject();
                params.put("fbAccountId", fbAccountScan.getFbAccountId());
                params.put("fbUserName", fbAccountScan.getFbUserName());
                params.put("fbPassword", fbAccountScan.getFbPassword());

                ThreadConfigs threadConfigs = new ThreadConfigs();
                ThreadConfig threadConfig = createThreadConfig(threadId, threadName, className, params);
                threadConfigs.getThreads().add(threadConfig);
                threadManager.processThreadConfigs(threadConfigs);
            } else {
                log.error("fbAccountScanId not exist!");
            }
        }
        return true;
    }

    @Override
    public boolean disableThreadScanPostByAccount(String fbAccountId) {
        log.info("Disable thread scan post by account " + fbAccountId);
        boolean isExistThreadByAccount = false;

        Collection<ManageableThread> collect = threadManager.getThreadList().values();
        List<ManageableThread> list = new ArrayList<ManageableThread>(collect);
        for (ManageableThread manageableThread : list) {
            if (manageableThread.getId().contains(fbAccountId)) {
                threadManager.stopThread(manageableThread.getId());
                isExistThreadByAccount = true;
                break;
            }
        }
        return true;
    }

    @Override
    public boolean checkEnableThreadScanComment() {

        return true;
    }

    public boolean enableThreadScanCommentForFbAccountId(String fbAccountId) {
        log.info("Enable thread scan post by account " + fbAccountId);
        boolean isExistThreadByAccount = false;

        Collection<ManageableThread> collect = threadManager.getThreadList().values();
        List<ManageableThread> list = new ArrayList<ManageableThread>(collect);
        for (ManageableThread manageableThread : list) {
            if (manageableThread.getId().contains(fbAccountId)) {
                threadManager.startThread(manageableThread.getId());
                threadManager.getThread(manageableThread.getId()).getStatus();
                isExistThreadByAccount = true;
                break;
            }
        }

        if (!isExistThreadByAccount) {
            FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(Long.valueOf(fbAccountId));
            if (fbAccountScan != null) {
                String threadId = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
                String threadName = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
                String className = "vn.yotel.jobsearch247.scan_posts.thread.ProcessScanPostsByFbAccountScan";
                boolean autoStart = true;
                int delayTime = 30;

                JSONObject params = new JSONObject();
                params.put("fbAccountId", fbAccountScan.getFbAccountId());
                params.put("fbUserName", fbAccountScan.getFbUserName());
                params.put("fbPassword", fbAccountScan.getFbPassword());

                ThreadConfigs threadConfigs = new ThreadConfigs();
                ThreadConfig threadConfig = createThreadConfig(threadId, threadName, className, params);
                threadConfigs.getThreads().add(threadConfig);
                threadManager.processThreadConfigs(threadConfigs);
            } else {
                log.error("fbAccountScanId not exist!");
            }
        }
        return true;
    }

    @Override
    public void pubsubHzEnableThreadScanPostByAccount(String fbAccountId) {
        try {
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_POST);
            topic.publish(fbAccountId);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParams();
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_POST);
            topic.publish(fbAccountId);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    @Override
    public void pubsubHzDisableThreadScanPostByAccount(String fbAccountId) {
        try {
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.DISABLE_THREAD_SCAN_POST);
            topic.publish(fbAccountId);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParams();
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.DISABLE_THREAD_SCAN_POST);
            topic.publish(fbAccountId);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    public static ThreadConfig createThreadConfig(String threadId, String threadName, String className, JSONObject params) {
        ThreadConfig threadConfig = new ThreadConfig();

        boolean autoStart = true;
        int delayTime = 30;
        int order = 1;
        boolean enabled = true;
        threadConfig.setId(threadId);
        threadConfig.setName(threadName);
        threadConfig.setClassName(className);
        threadConfig.setAutoStart(autoStart);
        threadConfig.setDelayTime(delayTime);
        threadConfig.setOrder(order);
        threadConfig.setEnabled(enabled);
        threadConfig.setParams(params);
        return threadConfig;
    }
}
