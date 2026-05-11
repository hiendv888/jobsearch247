package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.LocationArea;

import java.util.List;

@Repository(value = "locationAreaRepo")
public interface LocationAreaRepo extends JpaRepository<LocationArea, Integer> {
	@Query(value = "SELECT * FROM location_area loc WHERE loc.location_tags like (%:locationTags%) ORDER BY loc.id ASC LIMIT 1", nativeQuery = true)
	LocationArea getOneForLocationArea(@Param("locationTags")String locationTags);
	
	@Query(value = "SELECT * FROM location_area loc WHERE loc.location_tags like (%:locationTags%) and parent_id = 0 ORDER BY loc.id ASC LIMIT 1", nativeQuery = true)
	LocationArea getOneForLocationAreaParent(@Param("locationTags")String locationTags);
	
	@Query(value = "SELECT * FROM location_area loc WHERE loc.location_tags like (%:locationTags%) and (parent_id = 0 or parent_id = :parentId) ORDER BY loc.id ASC LIMIT 1", nativeQuery = true)
	LocationArea getOneForLocationAreaAndParentId(@Param("locationTags")String locationTags, @Param("parentId")int parentId);

	@Query(value = "SELECT l FROM LocationArea l WHERE " +
			"(:id IS NULL OR l.id = :id) AND " +
			"(:potentialLevel IS NULL OR l.potentialLevel = :potentialLevel) AND " +
			"(:parentId IS NULL OR l.parentId = :parentId) ORDER BY l.name ASC")
	public List<LocationArea> findBy(@Param("id")Long id, @Param("potentialLevel")Integer potentialLevel, @Param("parentId")Integer parentId);

	@Query(value = "SELECT l FROM LocationArea l WHERE " +
			"(:id IS NULL OR l.id = :id) AND " +
			"(l.potentialLevel in (:potentialLevels)) AND " +
			"(:parentId IS NULL OR l.parentId = :parentId) ORDER BY l.potentialLevel ASC, l.name ASC")
	public List<LocationArea> findBy(@Param("id")Long id, @Param("potentialLevels")List<Integer> potentialLevels, @Param("parentId")Integer parentId);

	@Query(value = "SELECT l.id, l.name FROM LocationArea l WHERE " +
			"(:id IS NULL OR l.id = :id) AND " +
			"(:potentialLevel IS NULL OR l.potentialLevel = :potentialLevel) AND " +
			"(:parentId IS NULL OR l.parentId = :parentId) ORDER BY l.name ASC")
	public List<Object[]> findKeyValueBy(@Param("id")Long id, @Param("potentialLevel")Integer potentialLevel, @Param("parentId")Integer parentId);

	@Query(value = "SELECT l.id, l.name FROM LocationArea l")
	List<Object[]> getListForChoice();

	@Query(
			value = "select " +
					" l.id, l.name, " +
					" (select lo.name name from location_area lo where l.parent_id = lo.id ), " +
					" l.location_tags  " +
					" from location_area l" +
					" order by l.id ASC \n-- #pageable\n",
			countQuery = " select count(*) from location_area ",
			nativeQuery = true)
	Page<Object[]> getpage(Pageable pageable);

	@Query (value = "select * from location_area l where l.id = :id", nativeQuery = true)
	LocationArea findById(@Param("id") Integer id);

	@Query(
			value = "select " +
					" l.id, l.name, " +
					" (select lo.name name from location_area lo where l.parent_id = lo.id ), " +
					" l.location_tags  " +
					" from location_area l" +
					" where l.name = :searchLocation" +
					" order by l.id ASC \n-- #pageable\n",
			countQuery = " select count(*) from location_area l where l.name = :searchLocation",
			nativeQuery = true)
	Page<Object[]> getLocationByName(@Param("searchLocation") String searchLocation, Pageable pageable);

	@Query ( value = "select * from location_area a where a.name = :locationName", nativeQuery = true)
    LocationArea findByName(@Param("locationName") String locationName);

	@Query(value = "SELECT l.id, l.name FROM LocationArea l where l.potentialLevel = :potentialLevel order by name asc")
	List<Object[]> getListForChoicesByPotentialLevel(@Param("potentialLevel") Integer potentialLevel);

	@Query(value = "SELECT l.id, l.name, l.potentialLevel, l.parentId FROM LocationArea l")
	List<Object[]> getListBasicLocation();

	@Query(value = "select l.id, case l1.name when l1.name is null then concat(l.name, \", \", l1.name) else l.name end " +
			"from location_area l \n" +
			"left join location_area l1 on l.parent_id = l1.id " +
			"where ( :administrativeLevel is null or l.administrative_level = :administrativeLevel)", nativeQuery = true)
    List<Object[]> findAllByAdministrativeLevel(@Param("administrativeLevel") Integer administrativeLevel);

	@Query(
			value = "select " +
					" l.id, l.name, " +
					" (select lo.name name from location_area lo where l.parent_id = lo.id ), " +
					" l.location_tags  " +
					" from location_area l" +
					" where l.id = :value" +
					" order by l.id ASC \n-- #pageable\n",
			countQuery = " select count(*) from location_area l where l.id = :value",
			nativeQuery = true)
    Page<Object[]> getLocationById(@Param("value") Integer value, Pageable pageable);
}
