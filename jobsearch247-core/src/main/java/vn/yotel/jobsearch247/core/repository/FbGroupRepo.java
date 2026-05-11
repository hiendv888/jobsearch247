package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbGroup;

import javax.xml.crypto.Data;
import java.util.Date;
import java.util.List;

@Repository (value = "fbGroupRepo")
public interface FbGroupRepo extends JpaRepository<FbGroup, Long> {

    @Query("SELECT fg FROM FbGroup fg WHERE (:fbGroupId IS NULL OR :fbGroupId='' OR :fbGroupId = fg.fbGroupId) " +
            "AND (:type IS NULL OR :type = fg.type) " +
            "AND (:status IS NULL OR :status = fg.status)")
    Page<FbGroup> getPage(@Param("fbGroupId") String fbGroupId, @Param("type") Integer type,
                          @Param("status") Integer status, Pageable pageable);

    @Query ( value = "SELECT g FROM FbGroup g where g.fbGroupId = :fbGroupId")
    FbGroup getByFbGroupId(@Param("fbGroupId") String fbGroupId);

    @Query(value = "SELECT g FROM FbGroup g WHERE g.status = 1")
    List<FbGroup> getAllActiveGroup();

    @Query(value = "SELECT g FROM FbGroup g WHERE g.status = 1 " +
                                                "AND (g.lastTimeScanPosts IS NULL OR g.lastTimeScanPosts < :lastScanPostMax) " +
                                                        "ORDER BY g.lastTimeScanPosts")
    List<FbGroup> getAllGroupAbleScanPost(@Param("lastScanPostMax") Date lastScanPostMax);

    @Query(value = "SELECT g FROM FbGroup g WHERE g.status = 1 AND g.fbAccountId = :fbAccountScanId")
    List<FbGroup> getActiveGroupsByFbAccountScanId(@Param("fbAccountScanId") Long fbAccountScanId);

    @Query(value = "select fb.id, fb.fb_group_name" +
            " from fb_group fb", nativeQuery = true)
    List<Object[]> getBaseChoice();
}
