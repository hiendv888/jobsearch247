package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.LogRequestFacebook;
import vn.yotel.jobsearch247.core.repository.LogRequestFacebookRepo;
import vn.yotel.jobsearch247.core.service.LogRequestFacebookService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.Resource;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service(value = "logRequestFacebookService")
public class LogRequestFacebookServiceImpl extends GenericBoImpl<LogRequestFacebook, Long> implements LogRequestFacebookService {

    @Resource LogRequestFacebookRepo logRequestFacebookRepo;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    @Override
    public LogRequestFacebookRepo getDAO() {
        return logRequestFacebookRepo;
    }

    @Override
    public void createLog(String fbUidAccountScan, String nodeId, Integer action, Integer cacheRequestSize, Integer configLimitRequest) {
        System.out.println(nodeId +", "+ fbUidAccountScan +" last request: " + sdf.format(new Date()));
        LogRequestFacebook log = new LogRequestFacebook();
        log.setTimeRequest(new Date());
        log.setFbUidAccountScan(fbUidAccountScan);
        log.setNodeId(nodeId);
        log.setAction(action);
        log.setCacheRequestSize(cacheRequestSize);
        log.setConfigLimitRequest(configLimitRequest);
        if (cacheRequestSize != null && configLimitRequest != null && configLimitRequest > 0) {
            int rate = (cacheRequestSize*100)/configLimitRequest;
            log.setRateUsedCache(rate);
        }
        logRequestFacebookRepo.save(log);
    }

    @Override
    public void createLog(String fbUidAccountScan, String nodeId, Integer action, Integer cacheRequestSize, Integer configLimitRequest,
                          Long distanceSecondsReal,Long distanceSecondsCfg, String description)
    {
        LogRequestFacebook logReq = new LogRequestFacebook();
        logReq.setTimeRequest(new Date());
        logReq.setFbUidAccountScan(fbUidAccountScan);
        logReq.setNodeId(nodeId);
        logReq.setAction(action);
        logReq.setCacheRequestSize(cacheRequestSize);
        logReq.setConfigLimitRequest(configLimitRequest);
        if (cacheRequestSize != null && configLimitRequest != null && configLimitRequest > 0) {
            int rate = (cacheRequestSize*100)/configLimitRequest;
            logReq.setRateUsedCache(rate);
        }
        logReq.setDistanceSecondsCfg(distanceSecondsCfg);
        logReq.setDistanceSecondReal(distanceSecondsReal);
        logReq.setDescription(description);
        logRequestFacebookRepo.save(logReq);
    }
}
