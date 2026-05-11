package vn.yotel.jobsearch247.scan_comments.listener;

import com.google.common.base.Strings;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import com.hazelcast.core.Message;
import com.hazelcast.core.MessageListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.service.ThreadManagerService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.Resource;

//@Component
public class EnableThreadScanCommentByAccount {
//    Logger logger = LoggerFactory.getLogger(EnableThreadScanCommentByAccount.class);
//    String registrationID = null;
//    HazelcastInstance client = null;
//
//    @Resource
//    ThreadManagerService threadManagerService;
//
//    public EnableThreadScanCommentByAccount() {
//        client = HazelcastUtil.hazelcastClient();
//        ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_COMMENT);
//        registrationID = topic.addMessageListener(new MessageListenerImpl());
//    }
//
//    public class MessageListenerImpl implements MessageListener<String> {
//        @Override
//        public void onMessage(Message<String> fbAccountId) {
//            logger.info("Enable thread scan post by Account " + fbAccountId.getMessageObject());
////            threadManagerService.enableThreadScanPostByAccount(fbAccountId.getMessageObject());
//        }
//    }
//
//    public void stop() throws Exception {
//        if (!Strings.isNullOrEmpty(registrationID)) {
//            ITopic<String> topic = client.getTopic(Constants.HazelcastTopicName.ENABLE_THREAD_SCAN_COMMENT);
//            topic.removeMessageListener(registrationID);
//        }
//    }
}
