package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.EmployerTracing;
import vn.yotel.jobsearch247.core.repository.EmployerTracingRepo;
import vn.yotel.jobsearch247.core.service.EmployerTracingService;

import javax.annotation.Resource;

@Service("employerTracingService")
public class EmployerTracingServiceImpl extends GenericBoImpl<EmployerTracing, Long> implements EmployerTracingService {
    @Resource
    EmployerTracingRepo employerTracingRepo;

    @Override
    public EmployerTracingRepo getDAO() {
        return employerTracingRepo;
    }
}
