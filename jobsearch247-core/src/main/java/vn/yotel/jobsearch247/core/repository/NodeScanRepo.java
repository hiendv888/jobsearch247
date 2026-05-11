package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.NodeScan;

import java.util.List;

@Repository(value = "nodeScanRepo")
public interface NodeScanRepo extends JpaRepository<NodeScan, Integer> {
    List<NodeScan> getAllByStatus(Integer status);
}
