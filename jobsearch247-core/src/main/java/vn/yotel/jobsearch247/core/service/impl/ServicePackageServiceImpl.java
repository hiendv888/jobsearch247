package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.repository.ServicePackageRepo;
import vn.yotel.jobsearch247.core.service.ServicePackageService;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.List;

@Service(value = "ServicePackageService")
@Transactional
public class ServicePackageServiceImpl extends GenericBoImpl<ServicePackage, Long> implements ServicePackageService {

    @Resource
    private ServicePackageRepo servicePackageRepo;

    @Override
    public ServicePackageRepo getDAO() {
        return servicePackageRepo;
    }

    @Override
    public ServicePackage findById(Long id) {
        return servicePackageRepo.findOne(id);
    }

    @Override
    public List<ServicePackage> ListSP() {
        return servicePackageRepo.findAll();
    }


    @Override
    public List<ServicePackage> findByStatus(Integer status) {
        return servicePackageRepo.findByStatus(status);
    }

    @Override
    public ServicePackage findByLocationId(Integer locationId) {
        return servicePackageRepo.findByLocationId(locationId);
    }
}
