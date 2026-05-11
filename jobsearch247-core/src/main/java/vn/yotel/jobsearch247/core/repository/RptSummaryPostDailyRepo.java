package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.RptSummaryPostDaily;

import java.util.Date;
import java.util.List;

@Repository(value = "rptSummaryPostDailyRepo")
public interface RptSummaryPostDailyRepo extends JpaRepository<RptSummaryPostDaily, Long> {

    @Query(value = "SELECT r FROM RptSummaryPostDaily r WHERE r.dateRpt = :dateRpt")
    List<RptSummaryPostDaily> getAllByDateRpt(@Param("dateRpt")Date dateRpt);

    @Query(value = "SELECT r FROM RptSummaryPostDaily r WHERE (r.dateRpt BETWEEN :fromDateRpt AND :toDateRpt)")
    Page<RptSummaryPostDaily> getPageByDateRpt(@Param("fromDateRpt") Date fromDateRpt,
                                               @Param("toDateRpt") Date toDateRpt,
                                               Pageable pageable);

    @Query(value = "select * from rpt_summary_post_daily r where r.date_rpt = :dateRpt and r.fb_group_id = :fbGroupId limit 1",
           nativeQuery = true)
    RptSummaryPostDaily findOneByDateRptAndFbGroupId(@Param("dateRpt") Date dateRpt,
                                                     @Param("fbGroupId") String fbGroupId);
}
