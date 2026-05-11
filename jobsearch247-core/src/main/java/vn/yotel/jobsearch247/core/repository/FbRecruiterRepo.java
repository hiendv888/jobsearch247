package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.FbRecruiter;

@Repository(value = "fbRecruiterRepo")
public interface FbRecruiterRepo extends JpaRepository<FbRecruiter, Long> {

    @Query(value = "select  * from fb_recruiter r where r.fb_uid = :fbUId limit 1", nativeQuery = true)
    FbRecruiter findOneByFbUId(@Param("fbUId") String fbUId);

    @Query(value = "select * from fb_recruiter r " +
                                "where (:lastId is null or r.id > :lastId) " +
                                    "and (r.phone_number is null or r.phone_number = '0') " +
                                    "order by r.created_time desc limit 1",
            nativeQuery = true)
    FbRecruiter getOneForCrawlMsisdn(@Param("lastId") Long lastId);
}
