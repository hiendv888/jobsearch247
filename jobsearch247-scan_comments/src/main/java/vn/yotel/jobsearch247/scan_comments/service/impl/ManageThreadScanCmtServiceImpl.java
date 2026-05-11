package vn.yotel.jobsearch247.scan_comments.service.impl;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.scan_comments.AppParamsScanCmt;
import vn.yotel.jobsearch247.scan_comments.service.ManageThreadScanCmtService;
import vn.yotel.thread.ManageableThread;
import vn.yotel.thread.ThreadManager;
import vn.yotel.thread.domain.ThreadConfig;
import vn.yotel.thread.domain.ThreadConfigs;

import javax.annotation.Resource;
import java.util.*;

@Service(value = "manageThreadScanCmtService")
@Slf4j
public class ManageThreadScanCmtServiceImpl implements ManageThreadScanCmtService {

    @Resource FbAccountScanService fbAccountScanService;
    @Resource ThreadManager threadManager;
    @Resource AppParamsScanCmt appParamsScanCmt;
    @Resource String nodeId;

    @Override
    public void checkAndOnOffThreadScanCmt() {
        /** ---------- Description ----------------------- */
            /** Get list account status=1, type=1 and create map */
            /** Get process scan cmt list (all, active, inactive) and create map */

            /** filter account not exist thread -> create thread */
            /** filter thread inactive in account list -> start process */
            /** filter thread active not in account list -> stop process */

            /** create thread */
            /** start process */
            /** stop process */

        /** ---------------------------------------------- */
            /** Get account status 1 type 1 list */
                List<FbAccountScan> activeScanCmtList = fbAccountScanService.getListAccScanCmt(nodeId);
                log.debug("activeScanCmtList.size {}", activeScanCmtList.size());
                Map<String, FbAccountScan> mapAccount = new HashMap<>();
                for (FbAccountScan fbAccountScan : activeScanCmtList) {
                    mapAccount.put(fbAccountScan.getFbAccountId()+"", fbAccountScan);
                    appParamsScanCmt.mapAcc_GroupCfgScan.put(String.valueOf(fbAccountScan.getFbAccountId()), fbAccountScan.getGroup());
                }

            /** Get process scan cmt list (all, active, inactive) */
                Collection<ManageableThread> threadCollect = threadManager.getThreadList().values();
                List<ManageableThread> threads = new ArrayList<ManageableThread>(threadCollect);
                Map<String, ManageableThread> mapThread = new HashMap<>();
                Map<String, ManageableThread> mapThreadActive = new HashMap<>();
                Map<String, ManageableThread> mapThreadInactive = new HashMap<>();
                for (ManageableThread manageableThread : threads) {
                    if (manageableThread.getId().contains("ProcessScanComments")) {
                        String fbAccountId = manageableThread.getId().split("-")[1];
                        mapThread.put(fbAccountId, manageableThread);
                        if (manageableThread.getStatus()) {
                            mapThreadActive.put(fbAccountId, manageableThread);
                        } else {
                            mapThreadInactive.put(fbAccountId, manageableThread);
                        }
                    }
                }
                log.info("mapThread {}, mapThreadActive {}, mapThreadInactive {}", mapThread.size(), mapThreadActive.size(), mapThreadInactive.size());

            /** filter account not exist thread => create thread */
                List<FbAccountScan> listForCreateThread = new ArrayList<>();
                for (String fbAccountId : mapAccount.keySet()) {
                    if (mapThread.get(fbAccountId) == null) {
                        listForCreateThread.add(mapAccount.get(fbAccountId));
                    }
                }
                log.debug("listForCreateThread.size() = {}", listForCreateThread.size());

            /** filter thread inactive in account list => start thread */
                List<ManageableThread> listForStartThread = new ArrayList<>();
                for (String fbAccountId : mapThreadInactive.keySet()) {
                    if (mapAccount.get(fbAccountId) != null) {
                        listForStartThread.add(mapThreadInactive.get(fbAccountId));
                    }
                }
                log.debug("listForStartThread.size() = {}", listForStartThread.size());

            /** filter thread active not in account list => stop thread */
                List<ManageableThread> listForStopThread = new ArrayList<>();
                for (String fbAccountId : mapThreadActive.keySet()) {
                    if (mapAccount.get(fbAccountId) == null) {
                        listForStopThread.add(mapThreadActive.get(fbAccountId));
                    }
                }
                log.debug("listForStopThread.size() = {}", listForStopThread.size());

            /** create thread */
                ThreadConfigs threadConfigs = new ThreadConfigs();
                for (FbAccountScan fbAccountScan : listForCreateThread) {
                    try {
                        if (fbAccountScan.getFbAccountId() == null
//                            || Strings.isNullOrEmpty(fbAccountScan.getFbUserName())
                            || Strings.isNullOrEmpty(fbAccountScan.getFbPassword())
                        ) {
                            log.error("Error create process scan cmt, fb_account_id or user_name or password not exist , fb_account.id = {}", fbAccountScan.getId());
                            continue;
                        }

                        String threadId = "ProcessScanComments-" + fbAccountScan.getFbAccountId();
                        String threadName = "ProcessScanComments-" + fbAccountScan.getFbAccountId();
                        String className = "vn.yotel.jobsearch247.scan_comments.thread.ProcessScanComments";
                        boolean autoStart = true;
                        int delayTime = 30;

                        JSONObject params = new JSONObject();
                        params.put("fbAccountId", fbAccountScan.getFbAccountId());
//                        params.put("fbUserName", fbAccountScan.getFbUserName());
//                        params.put("fbPassword", fbAccountScan.getFbPassword());

                        ThreadConfig threadConfig = createThreadConfig(threadId, threadName, className, params);
                        threadConfigs.getThreads().add(threadConfig);
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }
                }
                threadManager.processThreadConfigs(threadConfigs);

            /** start process */
                for (ManageableThread manageableThread : listForStartThread) {
                    threadManager.startThread(manageableThread.getId());
                }

            /** stop process */
                for (ManageableThread manageableThread : listForStopThread) {
                    threadManager.stopThread(manageableThread.getId());
                }

    }

    public static ThreadConfig createThreadConfig(String threadId, String threadName, String className, JSONObject params) {
        ThreadConfig threadConfig = new ThreadConfig();

        boolean autoStart = true;
        int delayTime = 10;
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
