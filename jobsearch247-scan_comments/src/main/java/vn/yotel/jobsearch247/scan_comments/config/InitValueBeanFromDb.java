package vn.yotel.jobsearch247.scan_comments.config;

import com.google.common.base.Strings;
import com.hazelcast.core.HazelcastInstance;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.LogRequestFacebookService;
import vn.yotel.jobsearch247.core.util.DetectCheckpointUtils;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class InitValueBeanFromDb {
    @Resource SysParamService sysParamService;
    @Resource Map<String /* group cfg */, Object> mapGroup_ConfigScan;
    @Resource FbAccountScanService fbAccountScanService;
    @Resource Map<String /* fbAccountId */, Object> mapAcc_GroupCfgScan;
    @Resource LogRequestFacebookService logRequestFacebookService;
    @Resource String nodeId;

    @PostConstruct
    public void initValueBean() {

        initMapGroup_ConfigScan();

        initMapAcc_GroupCfgScan();

        initParamDetectCheckpointUtils();
    }

    void initMapGroup_ConfigScan() {
        try {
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

    void initMapAcc_GroupCfgScan() {
        try {
            List<FbAccountScan> ableScanList = fbAccountScanService.getAllAccountAbleScan();
            for (FbAccountScan fbAccountScan : ableScanList) {
                try {
                    String group = fbAccountScan.getGroup();
                    String fbAccountId = String.valueOf(fbAccountScan.getFbAccountId());
                    if (!Strings.isNullOrEmpty(group) && !Strings.isNullOrEmpty(fbAccountId)) {
                        mapAcc_GroupCfgScan.put(fbAccountId, group);
                    }
                } catch (Throwable t) {
                    log.error("{}", t.getStackTrace());
                }
            }
        } catch (Throwable t) {
            log.error("{}", t.getStackTrace());
        }
    }

    void initParamDetectCheckpointUtils() {
        DetectCheckpointUtils.logRequestFacebookService = logRequestFacebookService;
        DetectCheckpointUtils.nodeId = nodeId;
    }
}
