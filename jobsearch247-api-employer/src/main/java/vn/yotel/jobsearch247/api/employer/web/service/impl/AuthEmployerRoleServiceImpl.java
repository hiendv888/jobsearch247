package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployerRole;
import vn.yotel.jobsearch247.api.employer.web.repository.AuthEmployerRoleRepo;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerRoleService;

import javax.annotation.Resource;

@Service("authEmployerRoleService")
public class AuthEmployerRoleServiceImpl extends GenericBoImpl<AuthEmployerRole, Long> implements AuthEmployerRoleService {

    @Resource
    AuthEmployerRoleRepo authEmployerRoleRepo;

    @Override
    public AuthEmployerRoleRepo getDAO() {
        return authEmployerRoleRepo;
    }
}
