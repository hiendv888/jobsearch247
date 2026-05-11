package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public interface CandidateJobService extends GenericBo<CandidateJob, Long> {
    CandidateJob findOneByTags(Long fbCandidateId, Long jobId, Integer locationId);

    Page<CandidateJob> page(Pageable pageable);

    Page<Object[]> getPageCandidateJob(Date searchDate1, Date searchDate2,int status, Pageable pageable);

    Page<Object[]> searchByJobNameOrByLocationName(String searchJob, String searchLocation, Pageable pageable);

    Page<Object[]> getPageCandidateJobByFilter(Date fromDate, Date toDate, String fbPostId, Long jobId, Integer locationId, Pageable pageable);

    Page<Object[]> getPageCandidateJobById(Long id, Pageable pageable);

    List<BigInteger> getListCandidateJobByStatusCheck(Integer statusDivisionPartner);

    CandidateJob getById(BigInteger id);

    CandidateJob getLastBeforeTimeForSetPostId(Date time);

    List<CandidateJob> getAllForDetectHotCandidate();

    List<BigInteger> getListCandidateJobByPostId(String fbPostId);
}
