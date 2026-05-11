package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.ServicePackageTransaction;

import java.util.Date;

public interface ServicePackageTransactionService extends GenericBo<ServicePackageTransaction, Long> {
    Page<Object[]> getPage(Date fromDate, Date toDate, String phoneNumber, String code, String locationName, Pageable pageable);
}
