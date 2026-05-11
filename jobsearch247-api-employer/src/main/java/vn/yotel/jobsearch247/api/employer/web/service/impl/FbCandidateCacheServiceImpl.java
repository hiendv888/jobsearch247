package vn.yotel.jobsearch247.api.employer.web.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.enums.AuthTypeEnum;
import vn.yotel.jobsearch247.api.employer.web.helper.CandidateHelper;
import vn.yotel.jobsearch247.api.employer.web.model.CandidateInfo;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CandidateSearchCommonDto;
import vn.yotel.jobsearch247.api.employer.web.service.FbCandidateCacheService;
import vn.yotel.jobsearch247.core.service.FbCandidateService;

import java.util.Date;
import java.util.List;

@Slf4j
@Service("fbCandidateCacheService")
public class FbCandidateCacheServiceImpl implements FbCandidateCacheService {
    @Autowired
    private FbCandidateService fbCandidateService;

    @Cacheable(CacheConfig.CANDIDATE_FREE_CACHE_NAME)
    public List<CandidateInfo> getTopFree() throws Exception {
        log.info(CacheConfig.initMessageInfo, CacheConfig.CANDIDATE_FREE_CACHE_NAME, CacheConfig.DATE_FORMAT.format(new Date()));
        Pageable pageable = new PageRequest(Constant.DEFAULT_CANDIDATE_PAGE_NUMBER,
                Constant.DEFAULT_CANDIDATE_PAGE_SIZE, CandidateSearchCommonDto.SortType.NEWEST.sort());
        List<Object[]> objects = fbCandidateService.getTop(pageable).getContent();
        return CandidateHelper.parseCandidateAllInfo(objects, AuthTypeEnum.GUEST);
    }
}
