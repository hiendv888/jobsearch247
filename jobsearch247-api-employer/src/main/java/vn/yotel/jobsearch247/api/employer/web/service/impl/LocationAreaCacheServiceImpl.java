package vn.yotel.jobsearch247.api.employer.web.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.service.LocationAreaCacheService;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.model.LocationBasic;
import vn.yotel.jobsearch247.core.service.LocationAreaService;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.util.Date;
import java.util.List;

@Slf4j
@Service("locationAreaCacheService")
public class LocationAreaCacheServiceImpl implements LocationAreaCacheService {
    @Autowired
    LocationAreaService locationAreaService;

    @Cacheable(CacheConfig.LIST_BASIC_LOCATION)
    public List<LocationBasic> getListBasicLocation() throws Exception {
        log.info(CacheConfig.initMessageInfo, CacheConfig.CANDIDATE_FREE_CACHE_NAME, CacheConfig.DATE_FORMAT.format(new Date()));
        List<Object[]> objects = locationAreaService.getListBasicLocation();
        BaseChoiceHelper.BaseChoiceMapper locationMapper = (source) -> {
            Object[] array = (Object[]) source;
            LocationBasic locationBasic = new LocationBasic();
            locationBasic.setValue(String.valueOf(array[0]));
            locationBasic.setLabel(String.valueOf(array[1]));
            locationBasic.setPotentialLevel(TypeConvert.parseObj(array[2], Integer.class));
            locationBasic.setParentId(TypeConvert.parseObj(array[3], Integer.class));
            return locationBasic;
        };
        return BaseChoiceHelper.buildList(objects, locationMapper);
    }
}
