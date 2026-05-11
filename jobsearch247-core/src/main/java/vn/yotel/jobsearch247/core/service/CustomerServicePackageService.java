package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public interface CustomerServicePackageService extends GenericBo<CustomerServicePackage, Long> {
    List<CustomerServicePackage> findBy(Long userId, Long servicePackageId, Integer status);

    List<CustomerServicePackage> updateStatus(List<Long> listId, Integer status);

    CustomerServicePackage findByCustomerUserIdAndServicePackageId(Long userId, Long servicePackageId);

    List<Object[]> getListByCustomerUserIdAndStatus(Long userId, Integer status);

    List<Object[]> getListByUserIdAndStatusOrderByLocationName(Long userId, Integer status);

    Page<Object[]> findPage(Timestamp fromDate, Timestamp toDate, String phoneNumber, Integer locationId, Pageable pageable);

    Page<Object[]> findByUserId(Long userId, Pageable pageable);
}