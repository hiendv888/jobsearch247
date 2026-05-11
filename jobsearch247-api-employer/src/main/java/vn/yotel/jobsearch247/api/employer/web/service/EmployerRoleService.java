package vn.yotel.jobsearch247.api.employer.web.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;

import java.util.List;

public interface EmployerRoleService extends GenericBo<EmployerRole, Long> {
    List<String> getRolesByUserIdAndStatus(Long userId, Integer status);
}
