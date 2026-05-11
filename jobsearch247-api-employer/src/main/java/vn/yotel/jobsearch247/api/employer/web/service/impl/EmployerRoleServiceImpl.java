package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;
import vn.yotel.jobsearch247.api.employer.web.repository.EmployerRoleRepo;
import vn.yotel.jobsearch247.api.employer.web.service.EmployerRoleService;

import javax.annotation.Resource;
import java.util.List;

@Service("employerRoleService")
public class EmployerRoleServiceImpl extends GenericBoImpl<EmployerRole, Long> implements EmployerRoleService {
    @Resource
    EmployerRoleRepo employerRoleRepo;

    @Override
    public EmployerRoleRepo getDAO() {
        return employerRoleRepo;
    }

    @Override
    public List<String> getRolesByUserIdAndStatus(Long userId, Integer status) {
        return employerRoleRepo.getRolesByUserIdAndStatus(userId, status);
    }
}
