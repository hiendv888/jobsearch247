package vn.yotel.jobsearch247.scan_posts.web.controller;

import com.hazelcast.cache.HazelcastExpiryPolicy;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.context.AppContext;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.service.CharacterSpecialService;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.service.ScanPostHistoryService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.jobsearch247.core.util.LimitRequestFbUtils;
import vn.yotel.jobsearch247.scan_posts.thread.ProcessScanPostsByFbAccountScan;

import javax.annotation.Resource;
import javax.cache.expiry.ExpiryPolicy;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Controller
@RequestMapping(value = "/test")
@Slf4j
public class TestController {

    @Resource Queue<String> scanAuthorIdForPostQueue;
    @Resource SysParamService sysParamService;
    @Resource Map<String, Object> mapGroup_ConfigScan;
    @Resource CharacterSpecialService characterSpecialService;

    @SneakyThrows
    @RequestMapping(value = "/scanPost")
    @ResponseBody
    public String scanPost() {
        ProcessScanPostsByFbAccountScan process = new ProcessScanPostsByFbAccountScan();
        process.loadParams();
        process.scanNewPostsOneGroup(fbGroupService.findOneByFbGroupId("469383163393248"));
        return "done";
    }

    @RequestMapping(value = "/update-str-special")
    @ResponseBody
    public String loadMapStrSpecial_strStandard() {
        log.debug("call loadMapStrSpecial_strStandard()");
        List<CharacterSpecial> listC = characterSpecialService.findAll();
        for (CharacterSpecial cs : listC) {
            try {
                HttpResponse<String> httpResponse = Unirest.post("http://localhost:8601/public/update-str-special")
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .field("strSpecial", cs.getStrSpecial())
                        .field("strStandard", cs.getStrStandard())
                        .asString();
                log.debug(httpResponse.getBody());
            } catch (Throwable throwable) {
                log.error("{}", throwable);
            }
        }
        return "success";
    }

    @RequestMapping(value = "/forceScanPost")
    @ResponseBody
    public String forceRetry() {
        String strJsonConfig = sysParamService.getAsString("_CONFIG_SCAN_GROUP_1_", "{}");
        JSONObject jsonObjectDb = new JSONObject(strJsonConfig);
        JSONObject jsonObjectCache = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_1_");
        jsonObjectCache.put("limit_request_one_hour", jsonObjectDb.get("limit_request_one_hour"));
        jsonObjectCache.put("min_seconds_between_requests", jsonObjectDb.get("min_seconds_between_requests"));
        return "OK";
    }

    @RequestMapping(value = "/test1")
    @ResponseBody
    public Map test1() {
        autoAssignGroupToFbAccountScan("sdjfsdjji");
        Map<String /* fbAccountScan */, Queue<String /* fbGroupId */>> map = (Map<String, Queue<String>>) AppContext.getBean("mapQueueScanPost");
        return map;
    }

    @RequestMapping(value = "/test1Clear")
    @ResponseBody
    public Map test1Clear() {
        Map<String /* fbAccountScan */, Queue<String /* fbGroupId */>> map = (Map<String, Queue<String>>) AppContext.getBean("mapQueueScanPost");
        for (Queue queue : map.values()) {
            queue.clear();
        }
        return map;
    }

    @RequestMapping(value = "/test1Show")
    @ResponseBody
    public Map test1Show() {
        Map<String /* fbAccountScan */, Queue<String /* fbGroupId */>> map = (Map<String, Queue<String>>) AppContext.getBean("mapQueueScanPost");
        return map;
    }

    @Resource
    FbGroupService fbGroupService;

    @Resource
    ScanPostHistoryService scanPostHistoryService;

    void autoAssignGroupToFbAccountScan(String fbGroupId) {
        Map<String /* fbAccountScan */, Queue<String /* fbGroupId */>> map = (Map<String, Queue<String>>) AppContext.getBean("mapQueueScanPost");
        if (map.size() == 0) {
            log.info("mapQueueScanPost have size = 0, Cannot assign group to queue!");
            return;
        }

        /** Assign for private group */
            // TODO

        /** Assign for public group */
            List<String /* fbGroupId */> listPublicGroupId = Arrays.asList("1","2","3","4","5","6","7","8","9","10","11","12","13","14",
                    "15","16","17","18","19","20","21","22","23","24","25","26","27","28","29",
                    "30","31","32","33","34","35","36","37","38","39",
                    "40","41","42","34","44","45","46","47","48","49"
                    );

            Random random = new Random();

            Map<Integer /* queueSize */, List<String /* fbAccountId */>> mapQueueSize = new HashMap<>();
//                FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);

            for (String fbAccountScanId : map.keySet()) {
                Queue<String> queue = map.get(fbAccountScanId);
                int sizeQueue = queue.size();
                List<String> list = mapQueueSize.get(sizeQueue);
                if (list == null) {
                    list = new ArrayList<>();
                    mapQueueSize.put(sizeQueue, list);
                }
                list.add(fbAccountScanId);
            }

            List<Integer> listKey = mapQueueSize.keySet().stream().collect(Collectors.toList());
            Collections.sort(listKey);
//            listKey.stream().sorted();
            Integer minKey = listKey.get(0);
            List<String> listAccountMinQueueSize = mapQueueSize.get(minKey);
            int indexMax = listAccountMinQueueSize.size()-1;
            int index = 0;
            if (indexMax > 0) {
                index = random.nextInt(indexMax);
            }
            String fbAccountScan = listAccountMinQueueSize.get(index);
            map.get(fbAccountScan).offer(fbGroupId);
    }

//    @SneakyThrows
//    @RequestMapping(value = "/testCache")
//    @ResponseBody
//    public String testHzCache() {
//        log.info("listFbGroupIdScanningPost {}", listFbGroupIdScanningPost);
//        remove_In_HzList_fbGroupId_Scanning_Post("230745067419440");
//        log.info("listFbGroupIdScanningPost {}", listFbGroupIdScanningPost);
//        return "okie";
//    }
//    List<String> listFbGroupIdScanningPost = HazelcastUtil.getList("listFbGroupIdScanningPost");
//    void remove_In_HzList_fbGroupId_Scanning_Post(String fbGroupId) {
//        try {
//            listFbGroupIdScanningPost.add(fbGroupId);
//        } catch (HazelcastClientNotActiveException e) {
//            listFbGroupIdScanningPost = HazelcastUtil.getList("listFbGroupIdScanningPost");
//            listFbGroupIdScanningPost.remove(fbGroupId);
//        }
//    }

    public static String generateRandomPassword(int len) {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijk"
                +"lmnopqrstuvwxyz!@#$%&";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++)
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }
}
