package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public interface FbCandidateService extends GenericBo<FbCandidate, Long> {
    FbCandidate findOneByFbUId(String fbUId);

    Page<FbCandidate> getPage(Pageable pageable);

    Page<Object[]> getTop(Pageable pageable);

    Page<Object[]> getTop(Long customerUserId, Pageable pageable);

    Page<Object[]> getTop(Long customerUserId, List<Integer> locationIdList, Pageable pageable);

    public Page<Object[]> searchAll(Pageable pageable);

    public Page<Object[]> searchAll(Long customerUserId, Pageable pageable);

    Page<Object[]> searchAllSaved(Long customerUserId, Pageable pageable);

    Page<Object[]> searchByJob(List<Long> jobIdList, Pageable pageable);

    Page<Object[]> searchByJob(Long customerUserId, List<Long> jobIdList, Pageable pageable);

    Page<Object[]> searchSavedByJob(Long customerUserId, List<Long> jobIdList, Pageable pageable);

    Page<Object[]> searchByLocation(List<Integer> locationIdList, Pageable pageable);

    Page<Object[]> searchByLocation(Long customerUserId, List<Integer> locationIdList, Pageable pageable);

    Page<Object[]> searchSavedByLocation(Long customerUserId, List<Integer> locationIdList, Pageable pageable);

    Page<Object[]> searchByJobAndLocation(List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable);

    Page<Object[]> searchSavedByJobAndLocation(Long customerUserId, List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable);

    Page<Object[]> searchByJobAndLocation(Long customerUserId, List<Long> jobIdList, List<Integer> locationIdList, Pageable pageable);

    List<Object[]>searchByCandidate(Long customerUserId, Long candidateId, List<Integer> listLocationId);

    List<Object[]>searchByCandidate(Long customerUserId, Long candidateId);

    List<BigInteger> getTotalCrawl(Date atTime, Date sevenDayAgo, Date thirtyDayAgo);

    long countNewCandidates(Date startOfDay);

    FbCandidate getOneBeforeId(Long lastId);
}
