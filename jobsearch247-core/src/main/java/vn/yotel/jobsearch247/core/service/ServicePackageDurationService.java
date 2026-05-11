package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.ServicePackageDuration;

import java.util.List;

public interface ServicePackageDurationService extends GenericBo<ServicePackageDuration, Long> {
    List<ServicePackageDuration> findByTypeAndStatus(String type, Integer status);
}
