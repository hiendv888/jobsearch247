package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbRecruiter;
import vn.yotel.jobsearch247.core.repository.FbRecruiterRepo;
import vn.yotel.jobsearch247.core.service.FbRecruiterService;

import javax.annotation.Resource;

@Service(value = "fbRecruiterService")
public class FbRecruiterServiceImpl extends GenericBoImpl<FbRecruiter, Long> implements FbRecruiterService {

    @Resource
    FbRecruiterRepo fbRecruiterRepo;

    @Override
    public FbRecruiterRepo getDAO() {
        return fbRecruiterRepo;
    }

    @Override
    public FbRecruiter findOneByFbUId(String fbUId) {
        return fbRecruiterRepo.findOneByFbUId(fbUId);
    }

    @Override
    public FbRecruiter getOneForCrawlMsisdn(Long lastId) {
        return fbRecruiterRepo.getOneForCrawlMsisdn(lastId);
    }
}
