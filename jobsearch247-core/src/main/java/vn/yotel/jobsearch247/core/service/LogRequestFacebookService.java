package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.LogRequestFacebook;

public interface LogRequestFacebookService extends GenericBo<LogRequestFacebook, Long> {
    void createLog(String fbUidAccountScan, String nodeId, Integer action, Integer cacheRequestSize, Integer configLimitRequest);

    void createLog(String fbUidAccountScan, String nodeId, Integer action, Integer cacheRequestSize,
                   Integer configLimitRequest, Long distanceSecondsReal, Long distanceSecondsCfg, String description);
}
