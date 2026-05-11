package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;
import vn.yotel.jobsearch247.core.repository.CustomerRequireRepo;
import vn.yotel.jobsearch247.core.service.CustomerRequireService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service(value = "customerRequireService")
@Transactional
public class CustomerRequireServiceImpl extends GenericBoImpl<CustomerRequire, Long> implements CustomerRequireService {
    @Resource
    CustomerRequireRepo customerRequireRepo;

    @Override
    public CustomerRequireRepo getDAO() {
        return customerRequireRepo;
    }

    @Override
    public CustomerRequire findByRequireCode(String requireCode) {
        return customerRequireRepo.findByRequireCode(requireCode);
    }

    @Override
    public Page<CustomerRequire> getPage(Pageable pageable, String requireType, String requireCode, String phoneNumber,
                                         String ip, Integer status, Date fromDate, Date toDate) {
        return customerRequireRepo.getPage(pageable, requireType, requireCode, phoneNumber, ip, status, fromDate, toDate);
    }

    @Override
    public List<CustomerRequire> findByPhoneNumberAndStatus(String phoneNumber, List<Integer> status) {
        return customerRequireRepo.findByPhoneNumberAndStatus(phoneNumber, status);
    }
}
