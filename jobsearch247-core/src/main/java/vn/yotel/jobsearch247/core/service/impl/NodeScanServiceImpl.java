package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.NodeScan;
import vn.yotel.jobsearch247.core.repository.NodeScanRepo;
import vn.yotel.jobsearch247.core.service.NodeScanService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "nodeScanService")
public class NodeScanServiceImpl extends GenericBoImpl<NodeScan, Integer> implements NodeScanService {

    @Resource NodeScanRepo nodeScanRepo;

    @Override
    public NodeScanRepo getDAO() {
        return nodeScanRepo;
    }

    @Override
    public List<NodeScan> getNodeScanActiveList() {
        return nodeScanRepo.getAllByStatus(1);
    }
}
