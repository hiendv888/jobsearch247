package vn.yotel.jobsearch247.scan_posts.listener;

import com.google.common.base.Strings;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.stereotype.Component;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.jobsearch247.scan_posts.service.ScanPostManagerService;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Queue;

@Component
@Slf4j
public class OfferScanPost {

    @Resource
    ScanPostManagerService scanPostManagerService;

    String registrationID = null;
    HazelcastInstance hazelcastClient = null;

    public OfferScanPost() {
    }

    @PostConstruct
    private void init() {
        try {
            loadParamsHazelcast();
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
            registrationID = topic.addMessageListener(new MessageListenerImpl());
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParameters();
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
            registrationID = topic.addMessageListener(new MessageListenerImpl());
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
            loadSuccess = loadParamsHazelcast();
            if (!loadSuccess) {
                log.error("reload Hz params fail");
                Thread.sleep(5000);
            }
        }
    }

    boolean loadParamsHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                Queue offerScanPostQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueue");
                offerScanPostQueue.size();
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }


    public class MessageListenerImpl implements MessageListener<String> {
        @SneakyThrows
        @Override
        public void onMessage(Message<String /* fbGroupId */> message) {
            log.info("event offer scan post from cms");
            scanPostManagerService.offerScanPostForFbGroup(message.getMessageObject());
        }
    }

    public void stop() throws Exception {
        if (!Strings.isNullOrEmpty(registrationID)) {
            try {
                ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
                topic.removeMessageListener(registrationID);
            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                reloadHazelcastParameters();
                ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
                topic.removeMessageListener(registrationID);
            }
        }
    }
}
