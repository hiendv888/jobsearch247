package vn.yotel.jobsearch247.scan_posts.listener;

import com.google.common.base.Strings;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import com.hazelcast.core.Message;
import com.hazelcast.core.MessageListener;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.ThreadManagerService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Component
@Slf4j
public class EnableThreadScanPostByAccount {
//    @Resource String hazelcast_groupName;
//    @Resource String group_password;
//    @Resource String[] hazelcast_address;

    String registrationID = null;
    HazelcastInstance client = null;

    @Resource ThreadManagerService threadManagerService;
    @Resource String nodeId;
    @Resource FbAccountScanService fbAccountScanService;

    public EnableThreadScanPostByAccount() {
    }

    @PostConstruct
    private void init() {
        client = HazelcastUtil.hazelcastClient();
        ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_POST);
        registrationID = topic.addMessageListener(new MessageListenerImpl());
    }

    public class MessageListenerImpl implements MessageListener<String> {
        @Override
        public void onMessage(Message<String> fbAccountId) {
            FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(Long.valueOf(fbAccountId.getMessageObject()));
            if (fbAccountScan != null && fbAccountScan.getNodeId().contains(nodeId)) {
                log.info("Enable thread scan post by Account " + fbAccountId.getMessageObject());
                threadManagerService.enableThreadScanPostByAccount(fbAccountId.getMessageObject());
            }
        }
    }

    public void stop() throws Exception {
        if (!Strings.isNullOrEmpty(registrationID)) {
            ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_POST);
            topic.removeMessageListener(registrationID);
        }
    }
}
