package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.ScanPostHistory;

import java.util.Date;

@Repository(value = "scanPostHistoryRepo")
public interface ScanPostHistoryRepo  extends JpaRepository<ScanPostHistory, Long> {

    @Query(value = "select * from scan_post_history h where h.fb_account_id_scan = :fbAccountId " +
                                                            "and h.started_scan_date > :date limit 1", nativeQuery = true)
    ScanPostHistory getLastHistoryByFbAccountIdAndDate(@Param("fbAccountId") String fbAccountId, @Param("date") Date date);
}
