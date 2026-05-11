package vn.yotel.jobsearch247.core.service.impl;

import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.service.CommunicateModuleService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

@Service(value = "communicateModuleService")
@Slf4j
public class CommunicateModuleServiceImpl implements CommunicateModuleService {
    @Override
    public void forceScanPostModuleReloadKeywordsRecruit() {
        try {
            HazelcastInstance client = HazelcastUtil.hazelcastClient();
            ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.FORCE_SCAN_POST_RELOAD_KEYWORDS_RECRUIT);
            topic.publish("force");
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            HazelcastInstance client = HazelcastUtil.hazelcastClient();
            ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.FORCE_SCAN_POST_RELOAD_KEYWORDS_RECRUIT);
            topic.publish("force");
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }
}
