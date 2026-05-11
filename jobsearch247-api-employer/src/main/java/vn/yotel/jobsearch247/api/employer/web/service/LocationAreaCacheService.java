package vn.yotel.jobsearch247.api.employer.web.service;

import vn.yotel.jobsearch247.core.model.LocationBasic;

import java.util.List;

public interface LocationAreaCacheService {
    List<LocationBasic> getListBasicLocation() throws Exception;
}
