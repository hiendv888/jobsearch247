package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Repository(value = "fbCandidateRepo")
public interface FbCandidateRepo extends JpaRepository<FbCandidate, Long> {

    @Query(value = "select * from fb_candidate c where c.fb_uid = :fbUId limit 1", nativeQuery = true)
    FbCandidate findOneByFbUId(@Param("fbUId") String fbUId);

    @Query("SELECT c FROM FbCandidate c order by updated_time DESC ")
    Page<FbCandidate> getPage(Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, " +
                    "la.name location_parent_name, la.id location_parent_id, cj.fb_link, c.avatar_info, cj.created_time " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join location_area la on l.parent_id = la.id " +
                    "where c.phone_number is not null and c.phone_number != '' and j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj ",
            nativeQuery = true)
    Page<Object[]> getTop(Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, " +
                    "la.name location_parent_name, la.id location_parent_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join location_area la on l.parent_id = la.id " +
                    "left join ( " +
                    "select s.candidate_job_id candidate_job_id " +
                    "from customer_candidate_job_saved s " +
                    "where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where :customer_user_id is not null " ,
            nativeQuery = true)
    Page<Object[]> getTop(@Param("customer_user_id") Long customerUserId, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, " +
                    "la.name location_parent_name, la.id location_parent_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join location_area la on l.parent_id = la.id " +
                    "left join ( " +
                    "select s.candidate_job_id candidate_job_id " +
                    "from customer_candidate_job_saved s " +
                    "where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where l.id in (:list_location_id) " +
                    "and j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where cj.location_id in (:list_location_id) and :customer_user_id is not null ",
            nativeQuery = true)
    Page<Object[]> getTop(@Param("customer_user_id") Long customerUserId,
                          @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join ( " +
                    "   select s.candidate_job_id candidate_job_id " +
                    "   from customer_candidate_job_saved s " +
                    "   where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
                    "inner join job j on cj.job_id = j.id " +
                    "where :customer_user_id is not null " +
                    "and j.status = 1 ",
            nativeQuery = true)
    Page<Object[]> searchAll(@Param("customer_user_id") Long customerUserId, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, cs.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id ",
            nativeQuery = true)
    Page<Object[]> searchAllSaved(@Param("customer_user_id") Long customerUserId, Pageable pageable);

    @Query(
            value = "select " +
                    "   cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "   l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "where j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
            "inner join job j on cj.job_id = j.id where " +
            "and j.status = 1 ",
            nativeQuery = true)
    Page<Object[]> searchAll(Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "where cj.job_id in (:list_job_id) " +
                    "and cj.location_id in (:list_location_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where cj.job_id in (:list_job_id) " +
                    "and cj.location_id in (:list_location_id) ",
            nativeQuery = true)
    Page<Object[]> searchByJobAndLocation(@Param("list_job_id") List<Long> jobIdList,
                                          @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, cs.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and cj.job_id in (:list_job_id) " +
                    "and cj.location_id in (:list_location_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and " +
                    "cj.job_id in (:list_job_id) and cj.location_id in (:list_location_id) ",
            nativeQuery = true)
    Page<Object[]> searchSavedByJobAndLocation(@Param("customer_user_id") Long customerUserId,
                                               @Param("list_job_id") List<Long> jobIdList,
                                               @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join ( " +
                    "   select s.candidate_job_id candidate_job_id " +
                    "   from customer_candidate_job_saved s " +
                    "   where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where cj.job_id in (:list_job_id) " +
                    "and cj.location_id in (:list_location_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where :customer_user_id is not null and cj.job_id in (:list_job_id) " +
                    "and cj.location_id in (:list_location_id) ",
            nativeQuery = true)
    Page<Object[]> searchByJobAndLocation(@Param("customer_user_id") Long customerUserId, @Param("list_job_id") List<Long> jobIdList,
                                          @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "where cj.job_id in (:list_job_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where cj.job_id in (:list_job_id) ",
            nativeQuery = true)
    Page<Object[]> searchByJob(@Param("list_job_id") List<Long> jobIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join ( " +
                    "   select s.candidate_job_id candidate_job_id " +
                    "   from customer_candidate_job_saved s " +
                    "   where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where cj.job_id in (:list_job_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "where :customer_user_id is not null and cj.job_id in (:list_job_id) ",
            nativeQuery = true)
    Page<Object[]> searchByJob(@Param("customer_user_id") Long customerUserId,
                               @Param("list_job_id") List<Long> jobIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, cs.candidate_job_id , c.id candidate_id" +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and cj.job_id in (:list_job_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and cj.job_id in (:list_job_id) ",
            nativeQuery = true)
    Page<Object[]> searchSavedByJob(@Param("customer_user_id") Long customerUserId,
                                    @Param("list_job_id") List<Long> jobIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "where cj.location_id in (:list_location_id) " +
                    "and j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "inner join job j on cj.job_id = j.id " +
                    "where cj.location_id in (:list_location_id) " +
                    "and j.status = 1 ",
            nativeQuery = true)
    Page<Object[]> searchByLocation(@Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join ( " +
                    "   select s.candidate_job_id candidate_job_id " +
                    "   from customer_candidate_job_saved s " +
                    "   where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where cj.location_id in (:list_location_id) " +
                    "and j.status = 1 " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) " +
                    "from candidate_job cj " +
                    "inner join job j on cj.job_id = j.id " +
                    "where :customer_user_id is not null and cj.location_id in (:list_location_id) " +
                    "and j.status = 1 ",
            nativeQuery = true)
    Page<Object[]> searchByLocation(@Param("customer_user_id") Long customerUserId,
                                    @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name location_name, l.id location_id, cj.fb_link, c.avatar_info, cj.created_time, cs.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "left join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and cj.location_id in (:list_location_id) " +
                    "\n-- #pageable\n",

            countQuery = "select count(*) from candidate_job cj " +
                    "inner join customer_candidate_job_saved cs " +
                    "on cj.id = cs.candidate_job_id " +
                    "where cs.customer_user_id = :customer_user_id and cj.location_id in (:list_location_id) ",
            nativeQuery = true)
    Page<Object[]> searchSavedByLocation(@Param("customer_user_id") Long customerUserId,
                                         @Param("list_location_id") List<Integer> locationIdList, Pageable pageable);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name district_name, l.id district_id, " +
                    "la.name province_name, la.id province_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join location_area la on l.parent_id = la.id " +
                    "left join ( " +
                    "select s.candidate_job_id candidate_job_id " +
                    "from customer_candidate_job_saved s " +
                    "where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where cj.fb_candidate_id = :candidate_id and cj.location_id in (:list_location_id) " +
                    "and j.status = 1 " +
                    "order by cj.created_time desc ",
            nativeQuery = true)
    List<Object[]> searchByCandidate(@Param("customer_user_id") Long customerUserId,
                                     @Param("candidate_id") Long candidateId, @Param("list_location_id") List<Integer> listLocationId);

    @Query(
            value = "select " +
                    "cj.id, c.full_name, c.gender, c.phone_number, c.fb_uid, c.info, j.name job_name, j.id job_id, " +
                    "l.name district_name, l.id district_id, " +
                    "la.name province_name, la.id province_id, cj.fb_link, c.avatar_info, cj.created_time, candidate_job_saved.candidate_job_id, c.id candidate_id " +
                    "from candidate_job cj " +
                    "left join fb_candidate c on cj.fb_candidate_id = c.id " +
                    "inner join job j on cj.job_id = j.id " +
                    "left join location_area l on cj.location_id = l.id " +
                    "left join location_area la on l.parent_id = la.id " +
                    "left join ( " +
                    "select s.candidate_job_id candidate_job_id " +
                    "from customer_candidate_job_saved s " +
                    "where s.customer_user_id = :customer_user_id " +
                    ") candidate_job_saved " +
                    "on cj.id = candidate_job_saved.candidate_job_id " +
                    "where cj.fb_candidate_id = :candidate_id " +
                    "and j.status = 1 " +
                    "order by cj.created_time desc",
            nativeQuery = true)
    List<Object[]> searchByCandidate(@Param("customer_user_id") Long customerUserId,
                                     @Param("candidate_id") Long candidateId);

    @Query(value = "select count(id) count from candidate_job cj " +
                    "where cj.created_time > :sevenDayAgo " +
                    "and cj.created_time < :atTime union all " +
                    "select count(id) count from candidate_job cj where cj.created_time > :thirtyDayAgo " +
                    "and cj.created_time < :atTime", nativeQuery = true)
    List<BigInteger> getTotalCrawl(@Param("atTime") Date atTime, @Param("sevenDayAgo") Date sevenDayAgo, @Param("thirtyDayAgo") Date thirtyDayAgo);

    @Query(value = "select count(id) from candidate_job where created_time >= :startOfDay", nativeQuery = true)
    long countNewCandidates(@Param("startOfDay") Date startOfDay);

    @Query(value = "select f from FbCandidate f where f.info is null ")
    Page<FbCandidate> getListEmptyInfo(Pageable pageable);

    @Query(value = "select * from fb_candidate where :lastId is null or id < :lastId and phone_number is null order by id desc limit 1", nativeQuery = true)
    FbCandidate getOneBeforeId(@Param("lastId") Long lastId);
}
