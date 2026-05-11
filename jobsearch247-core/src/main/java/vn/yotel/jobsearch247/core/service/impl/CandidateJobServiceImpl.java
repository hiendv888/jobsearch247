package vn.yotel.jobsearch247.core.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.repository.CandidateJobRepo;
import vn.yotel.jobsearch247.core.service.CandidateJobService;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Service(value = "candidateService")
@Slf4j
public class CandidateJobServiceImpl extends GenericBoImpl<CandidateJob, Long> implements CandidateJobService {

    @Resource
    CandidateJobRepo candidateJobRepo;

    @Override
    public CandidateJobRepo getDAO() {
        return candidateJobRepo;
    }

    @Override
    public CandidateJob getById(BigInteger id) {
        return candidateJobRepo.getById(id);
    }

    @Override
    public CandidateJob getLastBeforeTimeForSetPostId(Date time) {
        return candidateJobRepo.getLastBeforeTimeForSetPostId(time);
    }

    @Override
    public List<CandidateJob> getAllForDetectHotCandidate() {
        DateTime fromTime = (new DateTime()).minusWeeks(1);
        return candidateJobRepo.getAllForDetectHotCandidate(fromTime.toDate());
    }

    @Override
    public List<BigInteger> getListCandidateJobByStatusCheck(Integer statusDivisionPartner) {
        return candidateJobRepo.getListCandidateJobByStatusCheck(statusDivisionPartner);
    }

    @Override
    public CandidateJob findOneByTags(Long fbCandidateId, Long jobId, Integer locationId) {
        return candidateJobRepo.findOneByTags(fbCandidateId, jobId, locationId);
    }


    public Page<CandidateJob> page(Pageable pageable) {
        return candidateJobRepo.findAll(pageable);
    }

    @Override
    public Page<Object[]> getPageCandidateJob(Date searchDate1, Date searchDate2, int status, Pageable pageable) {
        return candidateJobRepo.getPageCandidateJob(searchDate1, searchDate2, status, pageable);
    }

    @Override
    public Page<Object[]> searchByJobNameOrByLocationName(String searchJob, String searchLocation, Pageable pageable) {
        return candidateJobRepo.searchByJobNameOrByLocationName(searchJob, searchLocation, pageable);
    }

    @Override
    public Page<Object[]> getPageCandidateJobByFilter(Date fromDate, Date toDate, String fbPostId, Long jobId, Integer locationId, Pageable pageable) {
        return candidateJobRepo.getPageCandidateJobByFilter(fromDate, toDate, fbPostId, jobId, locationId, pageable);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
    }

    @Override
    public Page<Object[]> getPageCandidateJobById(Long id, Pageable pageable) {
        return candidateJobRepo.getPageCandidateJobById(id, pageable);
    }

    @Override
    public List<BigInteger> getListCandidateJobByPostId(String fbPostId) {
        return candidateJobRepo.getListCandidateJobByPostId(fbPostId);
    }
}
