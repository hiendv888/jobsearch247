package vn.yotel.jobsearch247.scan_comments.schedule;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.scan_comments.AppParamsScanCmt;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ReloadConfigScheduled {

    @Resource Map<String /* group cfg */, Object> mapGroup_ConfigScan;
    @Resource SysParamService sysParamService;
    @Resource FbAccountScanService fbAccountScanService;
    @Resource Map<String /* fbAccountId */, Object> mapAcc_GroupCfgScan;
    @Resource String nodeId;

    @PostConstruct
    public void init() {
    }

    @Scheduled(cron = "0/60 * * * * ?")
    void runEach60s() {
    }

    @Scheduled(cron = "0 * * * * ?")
    void reloadConfig() {
        loadMapGroup_ConfigScan();
        log.debug(mapGroup_ConfigScan.toString());
    }

    void loadMapGroup_ConfigScan(){
        loadMapGroup_ConfigScan("6");
        loadMapGroup_ConfigScan("5");
        loadMapGroup_ConfigScan("4");
        loadMapGroup_ConfigScan("3");
        loadMapGroup_ConfigScan("2");
        loadMapGroup_ConfigScan("1");
    }

    void loadMapGroup_ConfigScan(String group) {
        try {
            String strJsonConfig = sysParamService.getAsString("_CONFIG_SCAN_GROUP_"+ group +"_", "{}");
            JSONObject jsonObjectDb = new JSONObject(strJsonConfig);
            JSONObject jsonObjectCache = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ group +"_");
            jsonObjectCache.put("limit_request_one_hour", jsonObjectDb.get("limit_request_one_hour"));
            jsonObjectCache.put("min_seconds_between_requests", jsonObjectDb.get("min_seconds_between_requests"));
            jsonObjectCache.put("millis_interval_sleeps_to_next_request", jsonObjectDb.get("millis_interval_sleeps_to_next_request"));
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    void reloadMapAcc_GroupCfg() { // run in ManageThreadScanCmtScheduled
        List<FbAccountScan> ableScanList = fbAccountScanService.getListAccScanCmt(nodeId);
        for (FbAccountScan fbAccountScan : ableScanList) {
            try {
                String group = fbAccountScan.getGroup();
                String fbAccountId = String.valueOf(fbAccountScan.getFbAccountId());
                if (!Strings.isNullOrEmpty(group) && !Strings.isNullOrEmpty(fbAccountId)) {
                    mapAcc_GroupCfgScan.put(fbAccountId, group);
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
    }
}
