package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;
import vn.yotel.jobsearch247.core.repository.CustomerServicePackageRepo;
import vn.yotel.jobsearch247.core.service.CustomerServicePackageService;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Service(value = "customerServicePackageService")
@Transactional
public class CustomerServicePackageServiceImpl extends GenericBoImpl<CustomerServicePackage, Long> implements CustomerServicePackageService {
    @Resource
    CustomerServicePackageRepo customerServicePackageRepo;

    @Override
    public CustomerServicePackageRepo getDAO() {
        return customerServicePackageRepo;
    }

    @Override
    public List<CustomerServicePackage> findBy(Long userId, Long servicePackageId, Integer status) {
        return customerServicePackageRepo.findBy(userId, servicePackageId, status);
    }

    @Override
    public List<CustomerServicePackage> updateStatus(List<Long> listId, Integer status) {
        return customerServicePackageRepo.updateStatus(listId, status);
    }

    @Override
    public CustomerServicePackage findByCustomerUserIdAndServicePackageId(Long userId, Long servicePackageId) {
        return customerServicePackageRepo.findByCustomerUserIdAndServicePackageId(userId, servicePackageId);
    }

    @Override
    public List<Object[]> getListByUserIdAndStatusOrderByLocationName(Long userId, Integer status) {
        return customerServicePackageRepo.getListByUserIdAndStatusOrderByLocationName(userId, status);
    }

    @Override
    public List<Object[]> getListByCustomerUserIdAndStatus(Long userId, Integer status) {
        return customerServicePackageRepo.getListByCustomerUserIdAndStatus(userId, status);
    }

    @Override
    public Page<Object[]> findPage(Timestamp fromDate, Timestamp toDate, String phoneNumber, Integer locationId, Pageable pageable) {
        return customerServicePackageRepo.findPage(fromDate, toDate, phoneNumber, locationId, pageable);
    }

    @Override
    public Page<Object[]> findByUserId(Long userId, Pageable pageable) {
        return customerServicePackageRepo.findByUserId(userId, pageable);
    }
}