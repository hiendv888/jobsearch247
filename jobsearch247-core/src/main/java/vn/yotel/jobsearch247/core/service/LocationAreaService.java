package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.model.BaseChoice;

import java.util.List;

public interface LocationAreaService extends GenericBo<LocationArea, Long> {

	LocationArea findOneByLocationArea(String areaTags);
	
	LocationArea findOneByLocationAreaParent(String areaTags);
	
    LocationArea findOneByLocationAreaAndParentId(String areaTags, int areaParentId);

    public List<LocationArea> findBy(Long id, Integer potentialLevel, Integer parentId);

    public List<LocationArea> findBy(Long id, List<Integer> potentialLevels, Integer parentId);

    public List<Object[]> findKeyValueBy(Long id, Integer potentialLevel, Integer parentId);

    List<Object[]> getListChoice();

    Page<Object[]> getLocationAreaPage(Pageable pageable);

    LocationArea findById(Integer id);

    public List<Object[]> getListBasicLocation();

    List<BaseChoice> getListForChoicesByPotentialLevel(Integer potentialLevel);

    Page<Object[]> getLocationByName(String searchLocation, Pageable pageable);

    LocationArea findByName(String locationName);

    List<BaseChoice> findAllByAdministrativeLevel(Integer administrativeLevel);

    Page<Object[]> getLocationById(Integer value, Pageable pageable);
}
