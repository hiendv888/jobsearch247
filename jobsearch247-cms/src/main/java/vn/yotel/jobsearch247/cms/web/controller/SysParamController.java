package vn.yotel.jobsearch247.cms.web.controller;

import com.google.gson.Gson;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.cms.model.data_form.ConfigScanModel;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.jpa.NodeScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.NodeScanService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

@Controller
@RequestMapping(value = "/sys_param")
@Slf4j
public class SysParamController {
    @Resource SysParamService sysParamService;
    @Resource FbAccountScanService fbAccountScanService;
    @Resource NodeScanService nodeScanService;
    Gson gson = new Gson();
    Map<String /* group cfg */, Object> mapGroup_ConfigScan = new HashMap<>();

    HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();
    Queue<Long /* fbPostId */> offerScanCommentQueue;
    Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
    Map<Long /* fbPostId */, String /* nodeId|fbAccId|timeMillisPut */> listFbPostIdScanningCmt;

    Queue<String /* fbGroupId */> offerScanPostQueue;
    Queue<String /* fbGroupId */> offerScanPostQueuePriority;
    Map<String /* fbGroupId */, String /* nodeId|fbAccId|timeMillisPut */> listFbGroupIdScanningPost;

    @PostConstruct
    public void init() {
        try {
            loadParametersHazelcast();
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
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

                offerScanPostQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueue");
                offerScanPostQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueuePriority");
                listFbGroupIdScanningPost = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbGroupIdScanningPost");
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }


    @RequestMapping (value = "/config_group_san.html", method = RequestMethod.GET)
    public String showConfigGroupScan(Model model) {
        log.info("SysParamController, showConfigGroupScan");

        ConfigScanModel cfgGr1 = getConfigScanModel("1");
        model.addAttribute("cfgGr1", cfgGr1);

        ConfigScanModel cfgGr2 = getConfigScanModel("2");
        model.addAttribute("cfgGr2", cfgGr2);

        ConfigScanModel cfgGr3 = getConfigScanModel("3");
        model.addAttribute("cfgGr3", cfgGr3);

        ConfigScanModel cfgGr4 = getConfigScanModel("4");
        model.addAttribute("cfgGr4", cfgGr4);

        ConfigScanModel cfgGr5 = getConfigScanModel("5");
        model.addAttribute("cfgGr5", cfgGr5);

        ConfigScanModel cfgGr6 = getConfigScanModel("6");
        model.addAttribute("cfgGr6", cfgGr6);

        return "/sys_param/config_group_scan";
    }

    ConfigScanModel getConfigScanModel(String group) {
        try {
            String strJsonConfigGr = sysParamService.getAsString("_CONFIG_SCAN_GROUP_" + group + "_", "{}");
            log.debug("strJsonConfigGr {}", strJsonConfigGr);
            JSONObject jsonObject = new JSONObject(strJsonConfigGr);
            ConfigScanModel configScanModel = new ConfigScanModel();
            configScanModel.setGroup(group);
            log.debug("jsonObject.get(\"limit_request_one_hour\") {}", jsonObject.get("limit_request_one_hour"));
            configScanModel.setLimit_request_one_hour((Integer) jsonObject.get("limit_request_one_hour"));
            configScanModel.setMin_seconds_between_requests((Integer) jsonObject.get("min_seconds_between_requests"));
            configScanModel.setMillis_interval_sleeps_to_next_request((Integer) jsonObject.get("millis_interval_sleeps_to_next_request"));
            return configScanModel;
        } catch (Throwable t) {
            log.error("{}", t.getStackTrace());
            return null;
        }
    }

    @RequestMapping (value = "/config_group_san.html", method = RequestMethod.POST)
    public String updateConfigScan(@ModelAttribute("configScanModel") @Valid ConfigScanModel configScanModel) {
        log.info("SysParamController, updateConfigScan(), group {}", configScanModel.getGroup());

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("millis_interval_sleeps_to_next_request", configScanModel.getMillis_interval_sleeps_to_next_request());
        jsonObject.put("min_seconds_between_requests", configScanModel.getMin_seconds_between_requests());
        jsonObject.put("limit_request_one_hour", configScanModel.getLimit_request_one_hour());
        String strJsonGrCfg = jsonObject.toString();
        String group = configScanModel.getGroup();
        sysParamService.createOrUpdate("_CONFIG_SCAN_GROUP_" + group + "_", strJsonGrCfg);
        log.debug("update cfgGr {} strJsonGrCfg {}", configScanModel.getGroup(), strJsonGrCfg);
        return "redirect:/sys_param/config_group_san.html";
    }

    @RequestMapping(value = "/hazelcast_param.html", method = RequestMethod.GET)
    public String showHzParam(Model model) {
        try {
            model.addAttribute("waitingScanPostPrioritySize", offerScanPostQueuePriority.size());
            model.addAttribute("waitingScanPostSize", offerScanPostQueue.size());
            model.addAttribute("GroupScanningPostSize", listFbGroupIdScanningPost.size());
//            log.info(gson.toJson(listFbGroupIdScanningPost));
            model.addAttribute("waitingScanCmtPrioritySize", offerScanCommentQueuePriority.size());
            model.addAttribute("waitingScanCmtSize", offerScanCommentQueue.size());
            model.addAttribute("PostScanningCmtSize", listFbPostIdScanningCmt.size());

            Integer amountAccScanningPost = 0, amountAccScanningCmt = 0;

            List<NodeScan> listNode = nodeScanService.findAll();
            NodeScan total = new NodeScan(); total.setNodeId("all"); total.setAmountAccRunning(0); total.setAmountAccActive(0);
            for (NodeScan nodeScan : listNode) {
                if (nodeScan.getStatus() != 1) {
                    nodeScan.setAmountAccActive(null);
                    nodeScan.setAmountAccRunning(null);
                } else {
                    IMap listAccRunningThisNode = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listAccRunningNode" + nodeScan.getNodeId());
                    nodeScan.setAmountAccRunning(listAccRunningThisNode.size());
                    total.setAmountAccRunning(total.getAmountAccRunning() + nodeScan.getAmountAccRunning());
                    if (nodeScan.getNodeId().contains("sp")) {
                        amountAccScanningPost += nodeScan.getAmountAccRunning();
                    }
                    if (nodeScan.getNodeId().contains("sc")) {
                        amountAccScanningCmt += nodeScan.getAmountAccRunning();
                    }

                    List<FbAccountScan> listAccActive = fbAccountScanService.getAllAccountActiveByNodeId(nodeScan.getNodeId());
                    nodeScan.setAmountAccActive(listAccActive.size());
                    total.setAmountAccActive(total.getAmountAccActive() + nodeScan.getAmountAccActive());
                }
            }
            listNode.add(total);
            model.addAttribute("listNode", listNode);

            model.addAttribute("amountAccScanningPost", amountAccScanningPost);
            model.addAttribute("amountAccScanningCmt", amountAccScanningCmt);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParameters();
            model.addAttribute("waitingScanPostPrioritySize", offerScanPostQueuePriority.size());
            model.addAttribute("waitingScanPostSize", offerScanPostQueue.size());
            model.addAttribute("GroupScanningPostSize", listFbGroupIdScanningPost.size());

            model.addAttribute("waitingScanCmtPrioritySize", offerScanCommentQueuePriority.size());
            model.addAttribute("waitingScanCmtSize", offerScanCommentQueue.size());
            model.addAttribute("PostScanningCmtSize", listFbPostIdScanningCmt.size());

            Integer amountAccScanningPost = 0, amountAccScanningCmt = 0;

            List<NodeScan> listNode = nodeScanService.findAll();
            NodeScan total = new NodeScan(); total.setNodeId("all"); total.setAmountAccRunning(0); total.setAmountAccActive(0);
            for (NodeScan nodeScan : listNode) {
                if (nodeScan.getStatus() != 1) {
                    nodeScan.setAmountAccActive(null);
                    nodeScan.setAmountAccRunning(null);
                } else {
                    IMap listAccRunningThisNode = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listAccRunningNode" + nodeScan.getNodeId());
                    nodeScan.setAmountAccRunning(listAccRunningThisNode.size());
                    total.setAmountAccRunning(total.getAmountAccRunning() + nodeScan.getAmountAccRunning());
                    if (nodeScan.getNodeId().contains("sp")) {
                        amountAccScanningPost += nodeScan.getAmountAccRunning();
                    }
                    if (nodeScan.getNodeId().contains("sc")) {
                        amountAccScanningCmt += nodeScan.getAmountAccRunning();
                    }

                    List<FbAccountScan> listAccActive = fbAccountScanService.getAllAccountActiveByNodeId(nodeScan.getNodeId());
                    nodeScan.setAmountAccActive(listAccActive.size());
                    total.setAmountAccActive(total.getAmountAccActive() + nodeScan.getAmountAccActive());
                }
            }
            listNode.add(total);
            model.addAttribute("listNode", listNode);

            model.addAttribute("amountAccScanningPost", amountAccScanningPost);
            model.addAttribute("amountAccScanningCmt", amountAccScanningCmt);
        }

        loadMapGroup_ConfigScan();
        List<FbAccountScan> accListActiveScan = fbAccountScanService.getAllByStatus(1);
        for (FbAccountScan fbAccountScan : accListActiveScan) {
            try {
//                log.debug("fbAccountScan.getGroup() {}", fbAccountScan.getGroup());
                String limitRequest = "NoData";
                String currentRequest = "NoData";
                String rate = "";

                try {
                    currentRequest = hazelcastClient.getMap(Constants.HzKey.PREFIX+fbAccountScan.getFbAccountId()).size() + "";
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadHazelcastParameters();
                    currentRequest = hazelcastClient.getMap(Constants.HzKey.PREFIX+fbAccountScan.getFbAccountId()).size() + "";
                }
                try {
                    JSONObject jsonObject = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ fbAccountScan.getGroup() + "_");
                    limitRequest = jsonObject.getInt("limit_request_one_hour") +"";
                    String minSecondsBetweenRequest = jsonObject.getInt("min_seconds_between_requests") + "";
                    String millisEachSleepToNextRequest = jsonObject.getInt("millis_interval_sleeps_to_next_request") + "";
                    fbAccountScan.setOtherInfo("min req->req: " + minSecondsBetweenRequest + "s, each sleep to next req: " + millisEachSleepToNextRequest + " millis");
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                try {
                    rate = "  (" +  (Integer.valueOf(currentRequest)*100/ Integer.valueOf(limitRequest)) + "%)";
                } catch (Throwable t) {
                }

                fbAccountScan.setCurrentRequest(currentRequest + " / " + limitRequest + rate);
            } catch (Throwable t) {
                log.error("{}", t);
                fbAccountScan.setCurrentRequest("NO DATA");
            }
        }
        model.addAttribute("accActiveScan", accListActiveScan);

        return "/sys_param/hazelcast_param";
    }

    void loadMapGroup_ConfigScan() {
        try {
            mapGroup_ConfigScan = new HashMap<>();

            String strJsonConfigGr1 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_1_", "{}");
            JSONObject cfgGr1 = new JSONObject(strJsonConfigGr1);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_1_", cfgGr1);

            String strJsonConfigGr2 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_2_", "{}");
            JSONObject cfgGr2 = new JSONObject(strJsonConfigGr2);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_2_", cfgGr2);

            String strJsonConfigGr3 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_3_", "{}");
            JSONObject cfgGr3 = new JSONObject(strJsonConfigGr3);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_3_", cfgGr3);

            String strJsonConfigGr4 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_4_", "{}");
            JSONObject cfgGr4 = new JSONObject(strJsonConfigGr4);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_4_", cfgGr4);

            String strJsonConfigGr5 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_5_", "{}");
            JSONObject cfgGr5 = new JSONObject(strJsonConfigGr5);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_5_", cfgGr5);

            String strJsonConfigGr6 = sysParamService.getAsString("_CONFIG_SCAN_GROUP_6_", "{}");
            JSONObject cfgGr6 = new JSONObject(strJsonConfigGr6);
            mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_6_", cfgGr6);
        } catch (Throwable t) {
            log.error("{}", t.getStackTrace());
        }
    }
}
