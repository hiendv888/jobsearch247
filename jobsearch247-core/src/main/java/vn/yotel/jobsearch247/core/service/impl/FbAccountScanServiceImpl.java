package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.repository.FbAccountScanRepo;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service (value = "fbAccountScanService")
public class FbAccountScanServiceImpl extends GenericBoImpl<FbAccountScan, Long> implements FbAccountScanService {

    @Resource
    FbAccountScanRepo fbAccountScanRepo;

    @Override
    public FbAccountScanRepo getDAO() {
        return fbAccountScanRepo;
    }

    @Override
    public List<FbAccountScan> getAllByStatus(Integer status) {
        return fbAccountScanRepo.getAllByStatus(status);
    }

    @Override
    public List<FbAccountScan> findAccount(Integer active) {
        return fbAccountScanRepo.findAccount(active);
    }

    @Override
    public List<FbAccountScan> getAllAccountAbleScan() {
        return fbAccountScanRepo.getAllAccountAbleScan();
    }

    @Override
    public List<FbAccountScan> getListAccAbleScanPost(String nodeId) {
        return fbAccountScanRepo.getAllByStatusAndTypeAndNodeId(1, 1, nodeId);
    }

    @Override
    public List<FbAccountScan> getListAccScanCmt(String nodeId) {
        return fbAccountScanRepo.getAllByStatusAndTypeAndNodeId(1, 1, nodeId);
    }

    @Override
    public List<FbAccountScan> getAllAccountActive() {
        return fbAccountScanRepo.getAllByStatus(1);
    }

    @Override
    public List<FbAccountScan> getAllAccountActiveByNodeId(String nodeId) {
        return fbAccountScanRepo.getAllByStatusAndNodeId(1, nodeId);
    }

    @Override
    public Page<FbAccountScan> getPage(Long fbAccountId, String fbUserName, Integer type, Integer status, Pageable pageable) {
        return fbAccountScanRepo.getPage(fbAccountId, fbUserName, type, status, pageable);
    }

    @Override
    public FbAccountScan findOneByFbAccountId(Long fbAccountId) {
        return fbAccountScanRepo.findByFbAccountId(fbAccountId);
    }

    @Override
    public boolean updateStatusCheckpoint(Long fbAccountId) {
        FbAccountScan fbAccountScan = findOneByFbAccountId(fbAccountId);
        if (fbAccountScan != null) {
            if (fbAccountScan.getStatus() != FbAccountScan.Status.CHECKPOINT.value()) {
                fbAccountScan.setStatus(FbAccountScan.Status.CHECKPOINT.value());
                fbAccountScan.setLastCheckpoint(new Date());
                update(fbAccountScan);
            }
            return true;
        } else {
            return false;
        }
    }

}
