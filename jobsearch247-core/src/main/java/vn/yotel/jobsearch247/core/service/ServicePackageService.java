package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;

import java.util.List;

public interface ServicePackageService extends GenericBo<ServicePackage, Long> {
    List<ServicePackage> ListSP();

    ServicePackage findById(Long id);

    List<ServicePackage> findByStatus(Integer status);

    ServicePackage findByLocationId(Integer locationId);
}
