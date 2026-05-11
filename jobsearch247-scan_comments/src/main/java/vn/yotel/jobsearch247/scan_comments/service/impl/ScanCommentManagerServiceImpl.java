package vn.yotel.jobsearch247.scan_comments.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.scan_comments.service.ScanCommentManagerService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service (value = "scanCommentManagerService")
@Slf4j
public class ScanCommentManagerServiceImpl implements ScanCommentManagerService {
    @Resource
    Map<String /* fbAccountScan */, Queue<String /* fbGroupPost */>> mapQueueScanComment;

    @Resource
    FbGroupService fbGroupService;

    @Resource
    FbGroupPostService fbGroupPostService;

    @Override
    public void offerScanPostForFbGroup(String fbPostId) {
        try {
            if (mapQueueScanComment.size() == 0) {
                log.info("mapQueueScanComment have size = 0, Cannot offer post to queue!");
                return;
            }

            FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
            if (fbGroupPost != null) {
                Queue<String> queueForGroupPost = mapQueueScanComment.get(fbGroupPost.getFbAccountScanId());
                if (queueForGroupPost != null) {
                    queueForGroupPost.offer(fbPostId);
                } else {
                    List<String> listFbAccountScan = new ArrayList<>();

                    listFbAccountScan = mapQueueScanComment.keySet().stream().collect(Collectors.toList());
                    Random random = new Random();

                    Map<Integer /* queueSize */, List<String /* fbAccountId */>> mapQueueSize = new HashMap<>();

                    for (String fbAccountScanId : listFbAccountScan) {
                        try {
                            Queue<String> queue = mapQueueScanComment.get(fbAccountScanId);
                            int sizeQueue = queue.size();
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
                    Collections.sort(listKey);
                    Integer minKey = listKey.get(0);
                    List<String> listAccountMinQueueSize = mapQueueSize.get(minKey);
                    int indexMax = listAccountMinQueueSize.size() - 1;
                    int index = 0;
                    if (indexMax > 0) {
                        index = random.nextInt(indexMax);
                    }
                    String fbAccountScan = listAccountMinQueueSize.get(index);
                    mapQueueScanComment.get(fbAccountScan).offer(fbPostId);
                }
            }

        } catch (Throwable t) {
            log.error("{}", t);
        }
    }
}
