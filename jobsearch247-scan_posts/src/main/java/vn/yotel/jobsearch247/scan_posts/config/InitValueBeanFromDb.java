package vn.yotel.jobsearch247.scan_posts.config;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.LogRequestFacebookService;
import vn.yotel.jobsearch247.core.util.DetectCheckpointUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class InitValueBeanFromDb {
    @Resource SysParamService sysParamService;
    @Resource Map<String, Object> mapGroup_ConfigScan;
    @Resource FbAccountScanService fbAccountScanService;
    @Resource Map<String /* fbAccountId */, Object> mapAcc_GroupCfgScan;
    @Resource LogRequestFacebookService logRequestFacebookService;
    @Resource String nodeId;
    @Resource Map<String , String> mapStrSpecial_strStandard;
    @Resource CharacterSpecialService characterSpecialService;

    @PostConstruct
    public void initValueBean() {

        initMapAcc_GroupCfgScan();

        initMapGroup_ConfigScan();

        initParamDetectCheckpointUtils();

        loadMapStrSpecial_strStandard();
    }

    @Scheduled(cron = "0/60 * * * * ?")
    void runEach60s() {
        loadMapStrSpecial_strStandard();
    }

    void loadMapStrSpecial_strStandard() {
        log.debug("call loadMapStrSpecial_strStandard()");
        List<CharacterSpecial> listC = characterSpecialService.getAllTypeWordByStatus(1);
        for (CharacterSpecial cs : listC) {
            mapStrSpecial_strStandard.put(cs.getStrSpecial(), cs.getStrStandard());
        }
//        log.debug("mapStrSpecial_strStandard {}", mapStrSpecial_strStandard);
    }

    void initMapGroup_ConfigScan() {
        try {
            putConfig("6");
            putConfig("5");
            putConfig("4");
            putConfig("3");
            putConfig("2");
            putConfig("1");
        } catch (Throwable t) {
            log.error("{}", t.getStackTrace());
        }
    }

    void putConfig(String group) {
        String strJsonConfigGr = sysParamService.getAsString("_CONFIG_SCAN_GROUP_"+ group +"_", "{}");
        JSONObject cfgGr = new JSONObject(strJsonConfigGr);
        mapGroup_ConfigScan.put("_CONFIG_SCAN_GROUP_"+ group +"_", cfgGr);
    }

    void initMapAcc_GroupCfgScan() {
        try {
            List<FbAccountScan> ableScanList = fbAccountScanService.getListAccAbleScanPost(nodeId);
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
