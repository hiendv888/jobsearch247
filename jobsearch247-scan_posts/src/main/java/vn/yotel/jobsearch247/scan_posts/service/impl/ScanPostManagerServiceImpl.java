package vn.yotel.jobsearch247.scan_posts.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.scan_posts.service.ScanPostManagerService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service (value = "scanPostManagerService")
@Slf4j
public class ScanPostManagerServiceImpl implements ScanPostManagerService {
    @Resource
    Map<String /* fbAccountScan */, Queue<String /* fbGroupId */>> mapQueueScanPost;

    @Resource
    FbGroupService fbGroupService;

    @Override
    public void offerScanPostForFbGroup(String fbGroupId) {
        try {
            log.info("call offerScanPostForFbGroup({})", fbGroupId);

            if (mapQueueScanPost.size() == 0) {
                log.info("mapQueueScanPost have size = 0, Cannot offer group to queue!, return!");
                return;
            }

            List<String> listFbAccountScan = new ArrayList<>();
            FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);
            if (fbGroup.getType() == FbGroup.Type.PRIVATE_GROUP.value()) {
                listFbAccountScan = fbGroup.getListFbAccountIdScan();
            } else if (fbGroup.getType() == FbGroup.Type.PUBLIC_GROUP.value()) {
                listFbAccountScan = mapQueueScanPost.keySet().stream().collect(Collectors.toList());
            }

            Random random = new Random();

            Map<Integer /* queueSize */, List<String /* fbAccountId */>> mapQueueSize = new HashMap<>();

            for (String fbAccountScanId : listFbAccountScan) {
                try {
                    Queue<String> queue = mapQueueScanPost.get(fbAccountScanId);
                    int sizeQueue = queue.size();
                    log.debug("sizeQueue = {}", sizeQueue);
                    List<String> list = mapQueueSize.get(sizeQueue);
                    if (list == null) {
                        list = new ArrayList<>();
                        mapQueueSize.put(sizeQueue, list);
                    }
                    list.add(fbAccountScanId);
                } catch (Throwable t) {
                    log.error("{}", t);
                }
            }

            List<Integer> listKey = mapQueueSize.keySet().stream().collect(Collectors.toList());
            if (listKey.size() == 0) {
                log.debug("Group private {} không có process của account tương ứng nào hoạt động", fbGroupId);
                return;
            }
            Collections.sort(listKey);
//            listKey.stream().sorted();
            Integer minKey = listKey.get(0);
            List<String> listAccountMinQueueSize = mapQueueSize.get(minKey);
            int indexMax = listAccountMinQueueSize.size() - 1;
            int index = 0;
            if (indexMax > 0) {
                index = random.nextInt(indexMax);
            }
            String fbAccountScan = listAccountMinQueueSize.get(index);
            mapQueueScanPost.get(fbAccountScan).offer(fbGroupId);
        } catch (Throwable t) {
            log.error("{}", t);
        } finally {
            log.info("MapQueue: {}", mapQueueScanPost);
        }
    }

    @Override
    public void scanAllGroupActive() {
        List<FbGroup>  fbGroupList = fbGroupService.getAllActiveGroup();
        for (FbGroup fbGroup : fbGroupList) {
            try {

            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
    }

    @Override
    public void requestJoinGroupForAllGroup() {

    }
}
