package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CustomerCandidateJobSaved;

public interface CustomerCandidateJobSavedService extends GenericBo<CustomerCandidateJobSaved, Long> {
    CustomerCandidateJobSaved findByCustomerUserIdAndAndCandidateJobId(Long userId, Long candidateJobId);
}
