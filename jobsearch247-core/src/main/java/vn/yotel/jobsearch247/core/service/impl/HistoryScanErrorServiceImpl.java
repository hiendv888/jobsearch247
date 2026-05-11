package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.HistoryScanError;
import vn.yotel.jobsearch247.core.repository.HistoryScanErrorRepo;
import vn.yotel.jobsearch247.core.service.HistoryScanErrorService;

import javax.annotation.Resource;

@Service(value = "historyScanErrorService")
public class HistoryScanErrorServiceImpl extends GenericBoImpl<HistoryScanError, Long> implements HistoryScanErrorService {

    @Resource
    HistoryScanErrorRepo historyScanErrorRepo;


    @Override
    public HistoryScanErrorRepo getDAO() {
        return historyScanErrorRepo;
    }


}
