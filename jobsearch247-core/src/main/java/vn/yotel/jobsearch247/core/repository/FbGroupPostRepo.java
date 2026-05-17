package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.method.P;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Repository(value = "fbGroupPostRepo")
public interface FbGroupPostRepo extends JpaRepository<FbGroupPost, Long> {

    FbGroupPost findByFbPostId(Long fbPostId);

    @Query(value = "SELECT * FROM fb_group_post gp WHERE gp._status_scan_cmt=0 ORDER BY gp.id ASC LIMIT 1", nativeQuery = true)
    FbGroupPost getOneForScanComment();

    @Query(value = "SELECT * FROM fb_group_post gp WHERE (gp.status = 0) ORDER BY gp.id ASC LIMIT 1000", nativeQuery = true)
    List<FbGroupPost> get1kByStatus();

    @Query(value = "SELECT gp.fbGroupId, COUNT(gp) FROM FbGroupPost gp WHERE ( gp.fbPostCreatedDate BETWEEN :fromDateRpt AND :toDateRpt) GROUP BY gp.fbGroupId")
    List<Object[]> summaryPostDaily(@Param("fromDateRpt")Date fromDateRpt, @Param("toDateRpt") Date toDateRpt);

    @Query(value = "SELECT COUNT(gp) FROM FbGroupPost gp WHERE ( gp.fbPostCreatedDate BETWEEN :fromDateRpt AND :toDateRpt) AND gp.fbGroupId = :fbGroupId")
    Integer summaryPostByDateRptAndFbGroupId(@Param("fromDateRpt")Date fromDateRpt,
                                                    @Param("toDateRpt") Date toDateRpt,
                                                    @Param("fbGroupId") String fbGroupId
    );

    @Query(value = "SELECT gp FROM FbGroupPost gp WHERE gp.status = 1")
    List<FbGroupPost> getAllStatus1();

    @Query(value = "SELECT gp FROM FbGroupPost gp WHERE gp.status = 1 AND gp.statusFilterRecruiterCandidate = 0")
    List<FbGroupPost> getAbleFilterList();

    @Query(value = "SELECT gp FROM FbGroupPost gp WHERE gp.status = 1 AND gp.fbAccountScanId = :fbAccountScanId")
    List<FbGroupPost> getAllStatus1ByFbAccountScanId(@Param("fbAccountScanId") Long fbAccountScanId);

    @Query(
            value = "select " +
                    "   fb.id, g.fb_group_name, fb.fb_post_created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    "   fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id , j.name job_name, fb.location_id, l.name location_name,  fb.post_content, " +
                    "   fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner " +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    " order by fb.id desc \n-- #pageable\n",
            countQuery = " select count(*) from fb_group_post",
            nativeQuery = true)
    Page<Object[]> getPageFbGroupPost(Pageable pageable);

    @Query(
            value = "select " +
                    " fb.id, g.fb_group_name, fb.created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    " fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id , j.name job_name, fb.location_id," +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name,  fb.post_content, " +
                    " fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner, " +
                    " fb.fb_group_id, fb.last_time_scan_cmt, fb.fb_post_id " +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    " left join location_area l1 on l.parent_id = l1.id" +
                    " where fb.id = :id" +
                    " order by fb.id desc",
            nativeQuery = true)
    List<Object[]> getFbGroupPostById(@Param("id") BigInteger id);

    @Query(
            value = "select " +
                    "   fb.id, g.fb_group_name, fb.fb_post_created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    "   fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id , j.name job_name, fb.location_id, l.name location_name,  fb.post_content," +
                    "   fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner, fb.fb_post_id " +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    " where fb.status != '1'" +
                    " order by fb.id desc \n-- #pageable\n",
            countQuery = " select count(*) from fb_group_post",
            nativeQuery = true)
    Page<Object[]> getPageFbGroupPostByStatus(Pageable pageable);

    @Query(
            value = "select " +
                    "   fb.id, g.fb_group_name, fb.fb_post_created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    "   fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id , j.name job_name, fb.location_id, l.name location_name,  fb.post_content," +
                    "   fb.fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner, fb.fb_post_id " +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    "  where fb.status = '1' " +
                    " order by fb.id desc \n-- #pageable\n",
            countQuery = " select count(*) from fb_group_post where fb.status = '1' ",
            nativeQuery = true)
    Page<Object[]> getPageFbGroupPostByStatusSuccess(Pageable pageable);

    @Query(
            value = "select " +
                    " fb.id, g.fb_group_name, fb.created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    " fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id, j.name job_name, fb.location_id," +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name, " +
                    " fb.post_content, " +
                    " fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner, " +
                    " fb.fb_group_id, fb.last_time_scan_cmt, fb.fb_post_id" +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id " +
                    " left join location_area l1 on l.parent_id = l1.id " +
                    " where fb.created_date >= :startDate and fb.created_date <= :endDate " +
                    " order by fb.created_date desc \n-- #pageable\n",
            countQuery = " select count(*) from fb_group_post fb where fb.created_date >= :startDate and fb.created_date <= :endDate",
            nativeQuery = true)
    Page<Object[]> getPageFbGroupPostByDateAndStatusAll(@Param("startDate") Date searchDate1, @Param("endDate") Date searchDate2, Pageable pageable);

    @Query(value = "select * from fb_group_post fgp where fgp.status = 1 order by fgp.last_time_scan_cmt limit 1",
            nativeQuery = true)
    FbGroupPost getFbGroupPostByStatus1AndBestLastTimeScanCmt();

    @Query(value = "SELECT * FROM fb_group_post p WHERE p.status = 1 AND (p.last_time_scan_cmt is null OR p.last_time_scan_cmt < :date) ORDER BY p.created_date DESC limit 7000", nativeQuery = true)
    List<FbGroupPost> getAllAbleScanCmt(@Param("date") Date date);

    @Query(value = "select * from fb_group_post where id = :id", nativeQuery = true)
    FbGroupPost getById(@Param("id") BigInteger id);

    @Query(
            value = "select " +
                    " fb.id, g.fb_group_name, fb.created_date, fb.post_author, fb.post_author_url, fb.post_link, fb._status_scan_cmt, fb.status, " +
                    " fb.job_tags, fb.location_tags, fb.org_tags, fb.salary_tags, fb.job_id , j.name job_name, fb.location_id, " +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name, " +
                    " fb.post_content, " +
                    " fb.status_system_check_partner, fb.status_division_partner, fb.status_data_process_of_partner, " +
                    " fb.fb_group_id, fb.last_time_scan_cmt, fb.fb_post_id" +
                    " from fb_group_post fb" +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    " left join location_area l1 on l.parent_id = l1.id" +
                    " where fb.created_date >= :startDate and fb.created_date <= :endDate and ( fb.status = :status or :status is null ) and ( :postId is null or fb.fb_post_id = :postId )" +
                    " and ( :groupId is null or :groupId = g.id ) and ( :jobId is null or :jobId = fb.job_id) and ( :locationId is null or :locationId = fb.location_id)" +
                    " order by fb.created_date desc \n-- #pageable\n",
            countQuery = " select count(*) " +
                    " from fb_group_post fb " +
                    " left join fb_group g on fb.fb_group_id = g.fb_group_id" +
                    " left join job j on fb.job_id = j.id" +
                    " left join location_area l on fb.location_id = l.id" +
                    " where fb.created_date >= :startDate and fb.created_date <= :endDate and ( fb.status = :status or :status is null ) and ( :postId is null or fb.fb_post_id = :postId ) " +
                    " and ( :groupId is null or :groupId = g.id ) and ( :jobId is null or :jobId = fb.job_id) and ( :locationId is null or :locationId = fb.location_id)",
            nativeQuery = true)
    Page<Object[]> getPageFbGroupPostByDateAndStatus(@Param("startDate") Date searchDate1, @Param("endDate") Date searchDate2, @Param("postId") Long post_id, @Param("groupId") Long group_id, @Param("jobId") Long job_id,
                                                     @Param("locationId") Integer location_id, @Param("status") Integer status, Pageable pageable);

    @Query(value = "select * from fb_group_post where fb_post_id = :postId", nativeQuery = true)
    FbGroupPost getByFbGroupId(@Param("postId") String postId);

    @Query(value = "select p.id" +
            " from fb_group_post p" +
            " where ( p.status_division_partner = :statusDivisionPartner or p.status_division_partner is null)  and ( p.status = 2 or p.status = 1 ) " +
            " order by p.status ASC, created_date DESC ", nativeQuery = true)
    List<BigInteger> getListFbGroupPostIdDivisionToPartner( @Param("statusDivisionPartner") Integer statusDivisionPartner);

    @Query(value = "SELECT * FROM fb_group_post p where p.id > 401541 and p.id < 409945 order by p.id desc", nativeQuery = true)
    List<FbGroupPost> listContentError();

    @Query(value = "SELECT p FROM FbGroupPost p WHERE p.id > :id1 AND p.id < :id2")
    List<FbGroupPost> getAllByIdFrame(@Param("id1") Long id1, @Param("id2") Long id2);

    @Query(value = "select * from fb_group_post where fb_post_created_date is null and page_url is not null order by id desc limit 1", nativeQuery = true)
    FbGroupPost getOneForTestConvertDate();

    @Query(value = "select * from fb_group_post where (:fromId is null or id > :fromId) and fb_post_created_date is null and page_url is not null limit 1", nativeQuery = true)
    FbGroupPost getOneForConvertDate(@Param("fromId") Long fromId);

    @Query(value = "select count(id) from fb_group_post where created_date >= :startOfDay", nativeQuery = true)
    long countNewPosts(@Param("startOfDay") Date startOfDay);

    @Query(value = "SELECT p FROM FbGroupPost p WHERE p.status = 1 " +
                                                "AND (p.fbPostCreatedDate BETWEEN :fromTime AND :toTime) " +
                                                "AND p.locationId is not null " +
                                                "AND (p.lastTimeScanCmt is null  OR p.lastTimeScanCmt < :lastTimeScanCmtEnd) " +
                                                    "ORDER BY p.lastTimeScanCmt ASC")
    List<FbGroupPost> getListByPostTimeFrameAndLastScanCmtEnd(@Param("fromTime") Date fromTime,
                                                                @Param("toTime") Date toTime,
                                                                @Param("lastTimeScanCmtEnd") Date lastTimeScanCmtEnd);

    @Query(value = "select * from fb_group_post where status = 1 and fb_post_created_date > date(date_add(now(), interval -7 day)) order by rand() limit 1", nativeQuery = true)
    FbGroupPost getOneRecruitPost();

    @Query(value = "select * from fb_group_post where status = 1 " +
                                                    "and fb_post_created_date > date(date_add(now(), interval -7 day)) " +
                                                    "and fb_group_id = :fbGroupId " +
                                                        "order by rand() " +
                                                            "limit 1",
            nativeQuery = true)
    FbGroupPost getOneRecruitPostByFbGroupId(@Param("fbGroupId") String fbGroupId);
}
