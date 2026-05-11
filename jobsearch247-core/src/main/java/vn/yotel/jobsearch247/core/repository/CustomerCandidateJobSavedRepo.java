package vn.yotel.jobsearch247.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.yotel.jobsearch247.core.jpa.CustomerCandidateJobSaved;

@Repository("customerCandidateJobSavedRepo")
public interface CustomerCandidateJobSavedRepo extends JpaRepository<CustomerCandidateJobSaved, Long> {
    CustomerCandidateJobSaved findByCustomerUserIdAndAndCandidateJobId(Long userId, Long candidateJobId);
}
