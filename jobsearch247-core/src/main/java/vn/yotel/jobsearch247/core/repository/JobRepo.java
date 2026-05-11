package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.yotel.jobsearch247.core.jpa.Job;

import java.util.List;

public interface JobRepo extends JpaRepository<Job, Long> {
	@Query(value = "SELECT * FROM job jd WHERE jd.related_tags like (%:jobTags%) and jd.status = 1 ORDER BY jd.id ASC LIMIT 1", nativeQuery = true)
	Job getOneForJob(@Param("jobTags")String jobTags);

	List<Job> findByNameContains(String name);

	@Query(value = "SELECT j.id, j.name, j.parentId FROM Job j where j.status = 1 and j.parentId = 0 order by j.name asc")
    List<Object[]> getListForChoices();

    @Query(value = "SELECT j.id, j.name, j.parentId FROM Job j where j.status = 1 order by j.name asc")
    List<Object[]> getListBasic();

	@Query( value = "select * from job j where j.name = :jobName", nativeQuery = true)
	Job findByName(@Param("jobName") String jobName);

	@Query( value = "select * from job j where ( j.id = :id or :id is null) " +
			" and (j.status = :status or :status is null) ", nativeQuery = true )
    List<Job> getList(@Param("id") Long id, @Param("status") Integer status);

	@Query(value = "SELECT j.id, j.name FROM job j " +
			" where j.parent_id = 0" +
			" order by j.name asc", nativeQuery = true)
	List<Object[]> getListAllForChoices();

	@Query(value = "SELECT j.id, j.name as name, j.infor, j.created_time, j.related_tags, j.status, j.parent_id, j1.name as parent_name" +
			" FROM job j" +
			" left join job j1 on j1.id = j.parent_id " +
			" where j.id = :id", nativeQuery = true)
	public List<Object[]> findJobById(@Param("id") Long id);

    List<Job> findByParentId(Long parentId);
}
