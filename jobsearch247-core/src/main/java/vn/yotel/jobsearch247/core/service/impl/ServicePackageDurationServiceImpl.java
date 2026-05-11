package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.ServicePackageDuration;
import vn.yotel.jobsearch247.core.repository.ServicePackageDurationRepo;
import vn.yotel.jobsearch247.core.service.ServicePackageDurationService;

import javax.annotation.Resource;
import java.util.List;

@Service("servicePackageDurationService")
public class ServicePackageDurationServiceImpl extends GenericBoImpl<ServicePackageDuration, Long>
        implements ServicePackageDurationService {

    @Resource
    ServicePackageDurationRepo servicePackageDurationRepo;

    @Override
    public ServicePackageDurationRepo getDAO() {
        return servicePackageDurationRepo;
    }

    @Override
    public List<ServicePackageDuration> findByTypeAndStatus(String type, Integer status) {
        return servicePackageDurationRepo.findByTypeAndStatus(type, status);
    }
}
