package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbRecruiter;

public interface FbRecruiterService extends GenericBo<FbRecruiter, Long> {
    FbRecruiter findOneByFbUId(String fbUId);

    FbRecruiter getOneForCrawlMsisdn(Long lastId);
}
