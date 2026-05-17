package vn.yotel.jobsearch247.core.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;
import vn.yotel.jobsearch247.core.repository.FbCandidateRepo;
import vn.yotel.jobsearch247.core.service.FbCandidateService;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

@Service(value = "fbCandidateService")
public class FbCandidateServiceImpl extends GenericBoImpl<FbCandidate, Long> implements FbCandidateService {

    @Resource
    FbCandidateRepo fbCandidateRepo;

    @Override
    public FbCandidateRepo getDAO() {
        return fbCandidateRepo;
    }

    @Override
    public FbCandidate findOneByFbUId(String fbUId) {
        return fbCandidateRepo.findOneByFbUId(fbUId);
    }

    @Override
    public Page<FbCandidate> getPage(Pageable pageable) {
        return fbCandidateRepo.getPage(pageable);
    }

    @Override
    public Page<Object[]> getTop(Pageable pageable) {
        return fbCandidateRepo.getTop(pageable);
    }

    @Override
    public Page<Object[]> getTop(Long customerUserId, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.getTop(customerUserId, locationIdList, pageable);
    }

    @Override
    public Page<Object[]> getTop(Long customerUserId, Pageable pageable) {
        return fbCandidateRepo.getTop(customerUserId, pageable);
    }

    @Override
    public Page<Object[]> searchAll(Pageable pageable) {
        return fbCandidateRepo.searchAll(pageable);
    }

    @Override
    public Page<Object[]> searchAllSaved(Long customerUserId, Pageable pageable) {
        return fbCandidateRepo.searchAllSaved(customerUserId, pageable);
    }

    @Override
    public Page<Object[]> searchSavedByJob(Long customerUserId, List<Long> jobIdList, Pageable pageable) {
        return fbCandidateRepo.searchSavedByJob(customerUserId, jobIdList, pageable);
    }

    @Override
    public Page<Object[]> searchSavedByLocation(Long customerUserId, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchSavedByLocation(customerUserId, locationIdList, pageable);
    }

    @Override
    public Page<Object[]> searchSavedByJobAndLocation(Long customerUserId, List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchSavedByJobAndLocation(customerUserId, jobIdList, locationIdList, pageable);
    }

    @Override
    public Page<Object[]> searchByJob(List<Long> jobIdList, Pageable pageable) {
        return fbCandidateRepo.searchByJob(jobIdList, pageable);
    }

    @Override
    public Page<Object[]> searchByLocation(List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchByLocation(locationIdList, pageable);
    }

    @Override
    public Page<Object[]> searchByJobAndLocation(List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchByJobAndLocation(jobIdList, locationIdList, pageable);
    }

    @Override
    public List<Object[]> searchByCandidate(Long customerUserId, Long candidateId) {
        return fbCandidateRepo.searchByCandidate(customerUserId, candidateId);
    }

    @Override
    public Page<Object[]> searchAll(Long customerUserId, Pageable pageable) {
        return fbCandidateRepo.searchAll(customerUserId, pageable);
    }

    @Override
    public Page<Object[]> searchByJob(Long customerUserId, List<Long> jobIdList, Pageable pageable) {
        return fbCandidateRepo.searchByJob(customerUserId, jobIdList, pageable);
    }

    @Override
    public Page<Object[]> searchByLocation(Long customerUserId, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchByLocation(customerUserId, locationIdList, pageable);
    }

    @Override
    public Page<Object[]> searchByJobAndLocation(Long customerUserId, List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable) {
        return fbCandidateRepo.searchByJobAndLocation(customerUserId, jobIdList, locationIdList, pageable);
    }

    @Override
    public List<Object[]> searchByCandidate(Long customerUserId, Long candidateId, List<Integer> listLocationId) {
        return fbCandidateRepo.searchByCandidate(customerUserId, candidateId, listLocationId);
    }

    @Override
    public List<BigInteger> getTotalCrawl(Date atTime, Date sevenDayAgo, Date thirtyDayAgo) {
        return fbCandidateRepo.getTotalCrawl(atTime, sevenDayAgo, thirtyDayAgo);
    }

    @Override
    public long countNewCandidates(Date startOfDay) {
        return fbCandidateRepo.countNewCandidates(startOfDay);
    }

    @Override
    public FbCandidate getOneBeforeId(Long lastId) {
        return fbCandidateRepo.getOneBeforeId(lastId);
    }
}
