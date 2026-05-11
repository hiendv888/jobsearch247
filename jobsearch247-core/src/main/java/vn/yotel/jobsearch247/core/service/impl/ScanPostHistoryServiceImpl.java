package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.ScanPostHistory;
import vn.yotel.jobsearch247.core.repository.ScanPostHistoryRepo;
import vn.yotel.jobsearch247.core.service.ScanPostHistoryService;

import javax.annotation.Resource;
import java.util.Date;

@Service(value = "scanPostHistoryService")
public class ScanPostHistoryServiceImpl extends GenericBoImpl<ScanPostHistory, Long> implements ScanPostHistoryService {
    @Resource
    ScanPostHistoryRepo scanPostHistoryRepo;

    @Override
    public ScanPostHistoryRepo getDAO() {
        return scanPostHistoryRepo;
    }

    @Override
    public ScanPostHistory getLastHistoryByFbAccountIdAndDate(String fbAccountId, Date date) {
        return scanPostHistoryRepo.getLastHistoryByFbAccountIdAndDate(fbAccountId, date);
    }
}
