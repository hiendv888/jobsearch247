package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbComment;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Repository(value = "candidateJobRepo")
public interface CandidateJobRepo extends JpaRepository<CandidateJob, Long> {

    @Query(value = "select * " +
            "from candidate_job c " +
            "where c.fb_candidate_id = :fbCandidateId " +
            "and (c.job_id is null or c.job_id = :jobId) " +
            "and (c.location_id is null or c.location_id = :locationId) " +
            "limit 1",
            nativeQuery = true)
    CandidateJob findOneByTags(@Param("fbCandidateId") Long fbCandidateId,
                               @Param("jobId") Long jobId,
                               @Param("locationId") Integer locationId);

    @Query(
            value = "select " +
                    " canJob.id, c.full_name, c.fb_uid, canJob.job_id, j.name job_name, canJob.location_id," +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name, " +
                    " canJob.fb_link, canJob.post_id, canJob.created_time, canJob.status_view, " +
                    " canJob.found_from " +
                    " from candidate_job canJob" +
                    " left join fb_candidate c on canJob.fb_candidate_id = c.id " +
                    " left join job j on canJob.job_id = j.id" +
                    " left join location_area l on canJob.location_id = l.id " +
                    " left join location_area l1 on l.parent_id = l1.id" +
                    " where canJob.created_time >= :searchDate1 and canJob.created_time <= :searchDate2 and canJob.status = :status " +
                    " order by canJob.fb_candidate_id desc \n-- #pageable\n",
            countQuery = " select count(*) from candidate_job canJob where canJob.created_time >= :searchDate1 and canJob.created_time <= :searchDate2 and canJob.status = :status ",
            nativeQuery = true)
    Page<Object[]> getPageCandidateJob(@Param("searchDate1") Date searchDate1, @Param("searchDate2") Date searchDate2, @Param("status") int status, Pageable pageable);

    @Query(
            value = "select " +
                    "    canJob.fb_candidate_id, c.full_name, c.gender, c.phone_number, j.name job_name, l.name location_name, canJob.created_time" +
                    " from candidate_job canJob" +
                    " left join fb_candidate c on canJob.fb_candidate_id = c.id " +
                    " left join job j on canJob.job_id = j.id" +
                    " left join location_area l on l.id = canJob.location_id " +
                    " where (:searchJob IS NULL OR j.name = :searchJob) AND ( :searchLocation IS NULL OR l.name = :searchLocation)" +
                    " order by canJob.fb_candidate_id desc \n-- #pageable\n",
            countQuery = "select count(*)" +
                    " from candidate_job canJob" +
                    " left join job j on canJob.job_id = j.id" +
                    " left join location_area l on l.id = canJob.location_id" +
                    " where (:searchJob IS NULL OR j.name = :searchJob) AND ( :searchLocation IS NULL OR l.name = :searchLocation)",
            nativeQuery = true)
    Page<Object[]> searchByJobNameOrByLocationName(@Param("searchJob") String searchJob, @Param("searchLocation") String searchLocation, Pageable pageable);

    @Query(
            value = "select " +
                    "    canJob.id, c.full_name, c.fb_uid, canJob.job_id, j.name job_name, canJob.location_id," +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name, canJob.fb_link, canJob.post_id, canJob.created_time, canJob.status_view, " +
                    "  canJob.found_from " +
                    " from candidate_job canJob" +
                    " left join fb_candidate c on canJob.fb_candidate_id = c.id " +
                    " left join job j on canJob.job_id = j.id" +
                    " left join location_area l on canJob.location_id = l.id " +
                    " left join location_area l1 on l.parent_id = l1.id " +
                    " where canJob.created_time >= :searchDate1 and canJob.created_time <= :searchDate2 and (:fbPostId is null or canJob.post_id = :fbPostId ) " +
                    " and (:jobId is null or canJob.job_id = :jobId) and ( :locationId is null or canJob.location_id = :locationId)" +
                    " order by canJob.fb_candidate_id desc \n-- #pageable\n",
            countQuery = " select count(*) from candidate_job canJob where canJob.created_time >= :searchDate1 and canJob.created_time <= :searchDate2 " +
                    " and (:fbPostId is null or canJob.post_id = :fbPostId ) and (:jobId is null or canJob.job_id = :jobId) and ( :locationId is null or canJob.location_id = :locationId) ",
            nativeQuery = true)
    Page<Object[]> getPageCandidateJobByFilter(@Param("searchDate1") Date fromDate, @Param("searchDate2") Date toDate, @Param("fbPostId") String fbPostId,
                                               @Param("jobId") Long jobId, @Param("locationId") Integer locationId, Pageable pageable);

    @Query(
            value = "select " +
                    "    canJob.id, c.full_name, c.fb_uid, canJob.job_id, j.name job_name, canJob.location_id," +
                    " case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end location_name, canJob.fb_link, canJob.post_id, canJob.created_time, canJob.status_view," +
                    "  canJob.found_from " +
                    " from candidate_job canJob" +
                    " left join fb_candidate c on canJob.fb_candidate_id = c.id " +
                    " left join job j on canJob.job_id = j.id" +
                    " left join location_area l on canJob.location_id = l.id" +
                    " left join location_area l1 on l.parent_id = l1.id " +
                    " where canJob.id = :id" +
                    " order by canJob.fb_candidate_id desc \n-- #pageable\n",
            countQuery = " select count(*) from candidate_job canJob where canJob.id = :id",
            nativeQuery = true)
    Page<Object[]> getPageCandidateJobById(@Param("id") Long id, Pageable pageable);

    @Query ( value = "select c.id " +
            " from candidate_job c " +
            " where c.status_division_partner = :statusDivisionPartner " +
            " order by c.created_time DESC", nativeQuery = true)
    List<BigInteger> getListCandidateJobByStatusCheck(@Param("statusDivisionPartner") Integer statusDivisionPartner);

    @Query( value = "select  * from candidate_job where id = :id", nativeQuery = true)
    CandidateJob getById( @Param("id") BigInteger id);


    @Query(value = "SELECT * FROM candidate_job c WHERE c.created_time <= :beforeTime and c.post_id is null order by c.created_time desc limit 1", nativeQuery = true)
    CandidateJob getLastBeforeTimeForSetPostId(@Param("beforeTime") Date beforeTime);

    @Query(value = "SELECT c FROM CandidateJob c WHERE c.createdTime > :fromTime and c.locationId is not null ORDER BY c.createdTime desc")
    List<CandidateJob> getAllForDetectHotCandidate(@Param("fromTime") Date fromTime);

    @Query( value = "select c.id from candidate_job c where c.post_id = :fbPostId ", nativeQuery = true)
    List<BigInteger> getListCandidateJobByPostId(@Param("fbPostId") String fbPostId);

}
