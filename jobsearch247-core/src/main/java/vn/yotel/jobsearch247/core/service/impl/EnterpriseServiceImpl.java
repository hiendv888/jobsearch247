package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.Enterprise;
import vn.yotel.jobsearch247.core.repository.EnterpriseRepo;
import vn.yotel.jobsearch247.core.service.EnterpriseService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "enterpriseService")
public class EnterpriseServiceImpl extends GenericBoImpl<Enterprise, Long> implements EnterpriseService {
    @Resource EnterpriseRepo enterpriseRepo;

    @Override
    public EnterpriseRepo getDAO() {
        return enterpriseRepo;
    }

    @Override
    public Enterprise findOneByLink(String link) {
        return enterpriseRepo.findOneByLink(link);
    }

    @Override
    public Enterprise getOneForScanMsisdnMuaban() {
        return enterpriseRepo.getOneForScanMsisdnMuaban();
    }

    @Override
    public List<Enterprise> getAllForScanMsisdnMuaban() {
        return enterpriseRepo.getAllForScanMsisdnMuaban();
    }

    @Override
    public Enterprise getOneForScanMsisdnChoTot() {
        return enterpriseRepo.getOneForScanMsisdnChoTot();
    }

    @Override
    public List<Enterprise> getAllForScanMsisdnChoTot() {
        return enterpriseRepo.getAllForScanMsisdnChoTot();
    }

    @Override
    public List<Enterprise> getAllMuabanNoMsisidn() {
        return enterpriseRepo.getAllMuabanNoMsisidn();
    }
}
