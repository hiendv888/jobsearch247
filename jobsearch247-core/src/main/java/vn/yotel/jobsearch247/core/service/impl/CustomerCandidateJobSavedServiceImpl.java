package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CustomerCandidateJobSaved;
import vn.yotel.jobsearch247.core.repository.CustomerCandidateJobSavedRepo;
import vn.yotel.jobsearch247.core.service.CustomerCandidateJobSavedService;

import javax.annotation.Resource;

@Service("customerCandidateJobSavedService")
public class CustomerCandidateJobSavedServiceImpl extends GenericBoImpl<CustomerCandidateJobSaved, Long> implements CustomerCandidateJobSavedService {
    @Resource
    CustomerCandidateJobSavedRepo customerCandidateJobSavedRepo;

    @Override
    public CustomerCandidateJobSavedRepo getDAO() {
        return customerCandidateJobSavedRepo;
    }

    @Override
    public CustomerCandidateJobSaved findByCustomerUserIdAndAndCandidateJobId(Long userId, Long candidateJobId) {
        return customerCandidateJobSavedRepo.findByCustomerUserIdAndAndCandidateJobId(userId, candidateJobId);
    }
}