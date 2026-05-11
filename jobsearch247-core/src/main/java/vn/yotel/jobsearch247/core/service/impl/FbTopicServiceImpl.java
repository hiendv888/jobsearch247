package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbTopic;
import vn.yotel.jobsearch247.core.repository.FbTopicRepo;
import vn.yotel.jobsearch247.core.service.FbTopicService;

import javax.annotation.Resource;

@Service(value = "fbTopicService")
public class FbTopicServiceImpl extends GenericBoImpl<FbTopic, Long> implements FbTopicService {

    @Resource
    FbTopicRepo fbTopicRepo;

    @Override
    public FbTopicRepo getDAO() {
        return fbTopicRepo;
    }


}
