package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.NodeScan;

import java.util.List;

public interface NodeScanService extends GenericBo<NodeScan, Integer> {
    List<NodeScan> getNodeScanActiveList();
}
