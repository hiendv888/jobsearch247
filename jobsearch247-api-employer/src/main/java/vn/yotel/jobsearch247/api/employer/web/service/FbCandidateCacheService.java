package vn.yotel.jobsearch247.api.employer.web.service;

import vn.yotel.jobsearch247.api.employer.web.model.CandidateInfo;

import java.util.List;

public interface FbCandidateCacheService {
    List<CandidateInfo> getTopFree() throws Exception;
}
