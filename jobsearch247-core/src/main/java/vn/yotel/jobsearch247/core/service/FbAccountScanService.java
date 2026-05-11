package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.repository.FbAccountScanRepo;

import java.util.List;

public interface FbAccountScanService extends GenericBo<FbAccountScan, Long> {
    FbAccountScanRepo getDAO();

    List<FbAccountScan> getAllByStatus(Integer status);

    List<FbAccountScan> getAllAccountAbleScan();

    List<FbAccountScan> getListAccAbleScanPost(String nodeId);

    List<FbAccountScan> getListAccScanCmt(String nodeId);

    List<FbAccountScan> getAllAccountActive();

    List<FbAccountScan> getAllAccountActiveByNodeId(String nodeId);

    Page<FbAccountScan> getPage(Long fbAccountId, String fbUserName, Integer type, Integer status, Pageable pageable);

    FbAccountScan findOneByFbAccountId(Long fbAccountId);

    boolean updateStatusCheckpoint(Long fbAccountId);

    List<FbAccountScan> findAccount(Integer active);
}
