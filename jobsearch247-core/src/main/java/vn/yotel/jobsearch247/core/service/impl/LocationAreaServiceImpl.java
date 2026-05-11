package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.repository.LocationAreaRepo;
import vn.yotel.jobsearch247.core.service.LocationAreaService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "locationAreaService")
public class LocationAreaServiceImpl extends GenericBoImpl<LocationArea, Long> implements LocationAreaService {
    @Resource
    private LocationAreaRepo locationRepo;

    @Override
    public LocationAreaRepo getDAO() {
        return locationRepo;
    }

    @Override
    public LocationArea findOneByLocationArea(String jobLocations) {
    	return locationRepo.getOneForLocationArea(jobLocations);
    }
    
    @Override
    public LocationArea findOneByLocationAreaParent(String jobLocations) {
    	return locationRepo.getOneForLocationAreaParent(jobLocations);
    }
    
    @Override
    public LocationArea findOneByLocationAreaAndParentId(String jobLocations, int parentId) {
        return locationRepo.getOneForLocationAreaAndParentId(jobLocations, parentId);
    }

    @Override
    public List<LocationArea> findBy(Long id, Integer potentialLevel, Integer parentId) {
        return locationRepo.findBy(id, potentialLevel, parentId);
    }

    @Override
    public List<Object[]> findKeyValueBy(Long id, Integer potentialLevel, Integer parentId) {
        return locationRepo.findKeyValueBy(id, potentialLevel, parentId);
    }

    @Override
    public List<Object[]> getListChoice() {
        return locationRepo.getListForChoice();
    }

    @Override
    public Page<Object[]> getLocationAreaPage(Pageable pageable) {
        return locationRepo.getpage(pageable);
    }

    @Override
    public LocationArea findById(Integer id) {
        return locationRepo.findById(id);
    }

    @Override
    public List<Object[]> getListBasicLocation() {
        return locationRepo.getListBasicLocation();
    }

    @Override
    public List<BaseChoice> getListForChoicesByPotentialLevel(Integer potentialLevel) {
        List<Object[]> objects = locationRepo.getListForChoicesByPotentialLevel(potentialLevel);
        return BaseChoiceHelper.buildList(objects);
    }

    @Override
    public Page<Object[]> getLocationByName(String searchLocation, Pageable pageable) {
        return locationRepo.getLocationByName(searchLocation, pageable);
    }

    @Override
    public List<LocationArea> findBy(Long id, List<Integer> potentialLevels, Integer parentId) {
        return locationRepo.findBy(id, potentialLevels, parentId);
    }

    @Override
    public LocationArea findByName(String locationName) {
        return locationRepo.findByName(locationName);
    }

    @Override
    public List<BaseChoice> findAllByAdministrativeLevel(Integer administrativeLevel) {
        List<Object[]> objects = locationRepo.findAllByAdministrativeLevel(administrativeLevel);
        return BaseChoiceHelper.buildList(objects);
    }

    @Override
    public Page<Object[]> getLocationById(Integer value, Pageable pageable) {
        return locationRepo.getLocationById(value, pageable);
    }
}
