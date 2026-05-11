package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CustomerInfo;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public interface CustomerInfoService extends GenericBo<CustomerInfo, Long> {
    CustomerInfo findByUserId(Long userId);

    CustomerInfo findByEmail(String email);

    Page<Object[]> findAccountCustomer( String phoneNumber, Pageable pageable);
}
