//package vn.yotel.jobsearch247.scan_posts.listener;
//
//import com.google.common.base.Strings;
//import com.hazelcast.core.HazelcastInstance;
//import com.hazelcast.core.ITopic;
//import com.hazelcast.core.Message;
//import com.hazelcast.core.MessageListener;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.codehaus.jackson.map.ObjectMapper;
//import org.springframework.stereotype.Component;
//import vn.yotel.admin.service.SysParamService;
//import vn.yotel.jobsearch247.core.Constants;
//import vn.yotel.jobsearch247.core.service.ThreadManagerService;
//import vn.yotel.jobsearch247.core.util.HazelcastUtil;
//
//import javax.annotation.PostConstruct;
//import javax.annotation.Resource;
//import java.util.List;
//
//@Component
//@Slf4j
//public class ForceReloadKeywordsRecruit {
//
//    @Resource
//    List<String> listKeywordRecruit;
//
//    @Resource
//    SysParamService sysParamService;
//
//    String registrationID = null;
//    HazelcastInstance client = null;
//    ObjectMapper objectMapper = new ObjectMapper();
//
//    public ForceReloadKeywordsRecruit() {
//    }
//
//    @PostConstruct
//    private void init() {
//        client = HazelcastUtil.hazelcastClient();
//        ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.FORCE_SCAN_POST_RELOAD_KEYWORDS_RECRUIT);
//        registrationID = topic.addMessageListener(new MessageListenerImpl());
//    }
//
//    public class MessageListenerImpl implements MessageListener<String> {
//        @SneakyThrows
//        @Override
//        public void onMessage(Message<String> message) {
//            log.info("Force reload list keyword recruit");
//            String strJsonListKeyword = sysParamService.getAsString(Constants.KeySysParam.LIST_KEYWORD_RECRUIT, "[]");
//            List<String> listKeyword = objectMapper.readValue(strJsonListKeyword, List.class);
//            listKeywordRecruit.clear();
//            listKeywordRecruit.addAll(listKeyword);
//            log.info("{}", listKeywordRecruit);
//        }
//    }
//
//    public void stop() throws Exception {
//        if (!Strings.isNullOrEmpty(registrationID)) {
//            ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.FORCE_SCAN_POST_RELOAD_KEYWORDS_RECRUIT);
//            topic.removeMessageListener(registrationID);
//        }
//    }
//}
