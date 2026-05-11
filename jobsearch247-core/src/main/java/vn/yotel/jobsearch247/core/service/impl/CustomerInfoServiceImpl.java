package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CustomerInfo;
import vn.yotel.jobsearch247.core.repository.CustomerInfoRepo;
import vn.yotel.jobsearch247.core.service.CustomerInfoService;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Service(value = "customerInfoService")
@Transactional
public class CustomerInfoServiceImpl extends GenericBoImpl<CustomerInfo, Long> implements CustomerInfoService {
    @Resource
    CustomerInfoRepo customerInfoRepo;

    @Override
    public CustomerInfoRepo getDAO() {
        return customerInfoRepo;
    }

    @Override
    public CustomerInfo findByUserId(Long userId) {
        return customerInfoRepo.findByUserId(userId);
    }

    @Override
    public CustomerInfo findByEmail(String email) {
        return customerInfoRepo.findByEmail(email);
    }

    @Override
    public Page<Object[]> findAccountCustomer(String phoneNumber, Pageable pageable) {
        return customerInfoRepo.findAccountCustomer( phoneNumber, pageable);
    }
}