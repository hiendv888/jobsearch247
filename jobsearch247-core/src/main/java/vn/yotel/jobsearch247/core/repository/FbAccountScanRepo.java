package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;

import java.util.List;

@Repository(value = "fbAccountScanRepo")
public interface FbAccountScanRepo extends JpaRepository<FbAccountScan, Long> {
    List<FbAccountScan> getAllByStatus(Integer status);

    List<FbAccountScan> getAllByStatusAndNodeId(Integer status, String nodeId);

    @Query("SELECT fas FROM FbAccountScan fas WHERE (:fbAccountId IS NULL OR :fbAccountId = fas.fbAccountId) " +
            "AND (:fbUserName IS NULL OR :fbUserName='' OR :fbUserName = fas.fbUserName)" +
            "AND (:type IS NULL OR :type = fas.type)" +
            "AND (:status IS NULL OR :status = fas.status)")
    Page<FbAccountScan> getPage(@Param("fbAccountId") Long fbAccountId, @Param("fbUserName")  String fbUserName,
                                @Param("type")  Integer type, @Param("status")  Integer status, Pageable pageable);

    FbAccountScan findByFbAccountId(Long fbAccountId);

    @Query(value = "SELECT a FROM FbAccountScan a WHERE a.status = 1 AND a.type = 1")
    List<FbAccountScan> getAllAccountAbleScan();

    @Query(value = "SELECT a FROM FbAccountScan a WHERE a.status = :status " +
                                                "AND a.type = :type " +
                                                "AND a.nodeId LIKE CONCAT('%', :nodeId, '%') ")
    List<FbAccountScan> getAllByStatusAndTypeAndNodeId(@Param("status") Integer status, @Param("type") Integer type,
                                                       @Param("nodeId") String nodeId);

    @Query(value = "SELECT a FROM FbAccountScan a WHERE a.status = :active or a.status = 0")
    List<FbAccountScan> findAccount( @Param("active") Integer active);
}
