package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;

import java.util.Date;
import java.util.List;

public interface CustomerRequireService extends GenericBo<CustomerRequire, Long> {
    CustomerRequire findByRequireCode(String requireCode);

    Page<CustomerRequire> getPage(Pageable pageable, String requireType, String requireCode,
                                  String phoneNumber, String ip, Integer status, Date fromDate, Date toDate
    );

    List<CustomerRequire> findByPhoneNumberAndStatus(String phoneNumber, List<Integer> status);
}
