package vn.yotel.jobsearch247.api.employer.web.controller;

import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.enums.AuthTypeEnum;
import vn.yotel.jobsearch247.api.employer.web.helper.CandidateHelper;
import vn.yotel.jobsearch247.api.employer.web.model.*;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CandidateSearchCommonDto;
import vn.yotel.jobsearch247.api.employer.web.service.AuthUserDataService;
import vn.yotel.jobsearch247.api.employer.web.service.FbCandidateCacheService;
import vn.yotel.jobsearch247.api.employer.web.service.impl.LocationAreaCacheServiceImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.CustomerCandidateJobSaved;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.model.LocationBasic;
import vn.yotel.jobsearch247.core.service.*;

import java.math.BigInteger;
import java.util.*;

@RestController
@RequestMapping("/candidate")
@Slf4j
public class FbCandidateController {
    @Value("${app.setting.allow.preview}")
    private boolean isAllowPreview;

    @Autowired
    private FbCandidateService fbCandidateService;

    @Autowired
    private FbCandidateCacheService fbCandidateCacheService;

    @Autowired
    private LocationAreaService locationAreaService;

    @Autowired
    private JobService jobService;

    @Autowired
    private LocationAreaCacheServiceImpl locationAreaCacheService;

    @Autowired
    private AuthUserDataService authUserDataService;

    @Autowired
    private ServicePackageService servicePackageService;

    @Autowired
    private CustomerCandidateJobSavedService customerCandidateJobSavedService;

    private ResponseEntity<ResponseData> getTopFree() throws Exception {
        Map<String, Object> response = new HashMap();
        List<CandidateInfo> candidateInfoList = fbCandidateCacheService.getTopFree();
        updateJobToParent(candidateInfoList);
        response.put("list", candidateInfoList);
        response.put("authType", AuthTypeEnum.GUEST);
        return RestResponseBuilder.buildSuccess(response);
    }

    private ResponseEntity<ResponseData> getTopForVip(AuthUserData authUserData) throws Exception {
        Map<String, Object> response = new HashMap();
        List<AuthServicePackage> authServicePackageList = authUserData.getAuthServicePackageList();
        Long userId = authUserData.getUserId();
        Pageable pageable = new PageRequest(Constant.DEFAULT_CANDIDATE_PAGE_NUMBER,
                Constant.DEFAULT_CANDIDATE_PAGE_SIZE, CandidateSearchCommonDto.SortType.NEWEST.sort());
        List<Object[]> objects;
        AuthLocation authLocation = authUserDataService.getAuthLocation(authServicePackageList);
        if (authLocation.getTypeMulti() == AuthLocation.TypeMulti.ALL) {
            objects = fbCandidateService.getTop(userId, pageable).getContent();
        } else {
            List<Integer> districtIds = new ArrayList<>();
            List<BaseChoice> locationChoiceList = authLocation.getLocationChoiceList();
            for (BaseChoice districtChoice : locationChoiceList) {
                districtIds.add(Integer.valueOf(districtChoice.getValue()));
            }
            objects = fbCandidateService.getTop(userId, districtIds, pageable).getContent();
        }

        List<CandidateInfo> candidateInfoList = CandidateHelper.parseCandidateAllInfo(objects, AuthTypeEnum.VIP_ACTIVE);
        updateJobToParent(candidateInfoList);
        response.put("list", candidateInfoList);
        response.put("authType", AuthTypeEnum.VIP_ACTIVE);
        return RestResponseBuilder.buildSuccess(response);
    }

    @RequestMapping(value = "/top")
    public ResponseEntity<ResponseData> getListTop() {
        try {
            AuthUserData authUserData = authUserDataService.getUserData();
            if (authUserData == null || !authUserData.isActiveVipAccount()) {
                return getTopFree();
            }
            return getTopForVip(authUserData);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    private void updateJobToParent(List<CandidateInfo> candidateInfoList) {
        List<Object[]> jobParentChoices = jobService.getListBasic();
        Map<Object, Integer> jobParentIndexMap = new HashMap<>();
        Map<Object, Object> jobParentIdMap = new HashMap<>();
        for (int index = 0; index < jobParentChoices.size(); index++) {
            Object[] objects = jobParentChoices.get(index);
            if (objects[2] != null && Long.valueOf(0).compareTo((Long) objects[2]) == 0) {
                jobParentIndexMap.put(objects[0], index);
            }
        }

        for (Object[] objects : jobParentChoices) {
            if (objects[2] != null && Long.valueOf(0).compareTo((Long) objects[2]) != 0) {
                jobParentIdMap.put(objects[0], objects[2]);
            }
        }
        for (CandidateInfo candidateInfo : candidateInfoList) {
            Long jobChildId = Long.valueOf(candidateInfo.getJobId().toString());
            if (jobParentIdMap.containsKey(Long.valueOf(jobChildId))) {
                Object jobParentId = jobParentIdMap.get(jobChildId);
                int jobParentIndex = jobParentIndexMap.get(jobParentId);
                candidateInfo.setJobId(BigInteger.valueOf((Long) jobParentChoices.get(jobParentIndex)[0]));
                candidateInfo.setJobName((String) jobParentChoices.get(jobParentIndex)[1]);
            }
        }
    }

    private Page<CandidateInfo> handleSearch(CandidateSearchCommonDto candidateSearchCommonDto, Long userId) throws Exception {
        boolean isSearchSaved = candidateSearchCommonDto.isSaveStatus();
        List<Long> jobIds = new ArrayList<>();
        List<Integer> locationIds = new ArrayList<>();
        Integer provinceId = candidateSearchCommonDto.getProvinceId();
        Integer districtId = candidateSearchCommonDto.getDistrictId();
        Long jobId = candidateSearchCommonDto.getJobId();
        Sort sort = Enums.getIfPresent(CandidateSearchCommonDto.SortType.class, candidateSearchCommonDto.getSort())
                .or(CandidateSearchCommonDto.SortType.NEWEST).sort();
        Page<Object[]> objectResults;

        Pageable pageable = new PageRequest(candidateSearchCommonDto.getPage(), Constant.DEFAULT_CANDIDATE_PAGE_SIZE, sort);
        if (districtId != null) {
            locationIds.add(districtId);
        } else if (provinceId != null) {
            locationIds.add(provinceId);
            List<LocationBasic> locationBasics = locationAreaCacheService.getListBasicLocation();
            BaseChoiceHelper.BaseChoiceFilter<LocationBasic> parentFilter = locationBasic ->
                    provinceId.equals((locationBasic).getParentId());
            List<BaseChoice> districtChoices = BaseChoiceHelper.filter(locationBasics, parentFilter);
            for (BaseChoice districtChoice : districtChoices) {
                locationIds.add(Integer.valueOf(districtChoice.getValue()));
            }
        }
        if (jobId != null) {
            jobIds.add(jobId);
            List<Job> childJobList = jobService.findByParentId(jobId);
            for (Job job : childJobList) {
                jobIds.add(job.getId());
            }
        }

        boolean isEmptyJobId = CollectionUtils.isEmpty(jobIds);
        boolean isEmptyLocationId = CollectionUtils.isEmpty(locationIds);
        boolean isEmptyUserId = userId == null;
        List<CandidateInfo> candidateBasicList;
        if (isEmptyUserId) {
            if (isEmptyJobId && isEmptyLocationId) {
                objectResults = fbCandidateService.searchAll(pageable);
            } else if (isEmptyJobId) {
                objectResults = fbCandidateService.searchByLocation(locationIds, pageable);
            } else if (isEmptyLocationId) {
                objectResults = fbCandidateService.searchByJob(jobIds, pageable);
            } else objectResults = fbCandidateService.searchByJobAndLocation(jobIds, locationIds, pageable);
            candidateBasicList = CandidateHelper.parseCandidateBasic(candidateSearchCommonDto, objectResults.getContent(), AuthTypeEnum.GUEST);
        } else if (isSearchSaved) {
            if (isEmptyJobId && isEmptyLocationId) {
                objectResults = fbCandidateService.searchAllSaved(userId, pageable);
            } else if (isEmptyJobId) {
                objectResults = fbCandidateService.searchSavedByLocation(userId, locationIds, pageable);
            } else if (isEmptyLocationId) {
                objectResults = fbCandidateService.searchSavedByJob(userId, jobIds, pageable);
            } else
                objectResults = fbCandidateService.searchSavedByJobAndLocation(userId, jobIds, locationIds, pageable);
            candidateBasicList = CandidateHelper.parseCandidateBasic(candidateSearchCommonDto, objectResults.getContent(), AuthTypeEnum.VIP_ACTIVE);
        } else {
            if (isEmptyJobId && isEmptyLocationId) {
                objectResults = fbCandidateService.searchAll(userId, pageable);
            } else if (isEmptyJobId) {
                objectResults = fbCandidateService.searchByLocation(userId, locationIds, pageable);
            } else if (isEmptyLocationId) {
                objectResults = fbCandidateService.searchByJob(userId, jobIds, pageable);
            } else objectResults = fbCandidateService.searchByJobAndLocation(userId, jobIds, locationIds, pageable);
            candidateBasicList = CandidateHelper.parseCandidateBasic(candidateSearchCommonDto, objectResults.getContent(), AuthTypeEnum.VIP_ACTIVE);
        }
        if (jobIds.size() > 1) {
            Job parentJob = jobService.findOne(jobId);
            if (parentJob == null) {
                return new PageImpl<>(candidateBasicList, pageable, objectResults.getTotalElements());
            }
            for (CandidateInfo candidateInfo : candidateBasicList) {
                candidateInfo.setJobId(BigInteger.valueOf(jobId));
                candidateInfo.setJobName(parentJob.getName());
            }
        } else {
            updateJobToParent(candidateBasicList);
        }
        return new PageImpl<>(candidateBasicList, pageable, objectResults.getTotalElements());
    }

    private ResponseEntity<ResponseData> searchByGuest(@RequestBody CandidateSearchCommonDto candidateSearchCommonDto) throws Exception {
        CandidateSearchResult candidateSearchResult = new CandidateSearchResult();
        ServicePackage servicePackage = servicePackageService.findByLocationId(candidateSearchCommonDto.getProvinceId());
//        if (servicePackage == null) {
//            return RestResponseBuilder.buildValidError(null);
//        }
//        if (!isAllowPreview && !(candidateSearchCommonDto.getDistrictId() == null &&
//                CandidateSearchCommonDto.SortType.NEWEST.name().equals(candidateSearchCommonDto.getSort()))) {
//            return RestResponseBuilder.buildAuthDeny(servicePackage.getLocationName());
//        }
        candidateSearchCommonDto.setPage(isAllowPreview ? candidateSearchCommonDto.getPage()
                : Constant.DEFAULT_CANDIDATE_PAGE_NUMBER);
        candidateSearchCommonDto.setPageSize(Constant.DEFAULT_CANDIDATE_PAGE_SIZE);
        candidateSearchCommonDto.setSaveStatus(false);
        Page<CandidateInfo> candidateBasicPage = handleSearch(candidateSearchCommonDto, null);
        CandidateHelper.hideImportantInfo(candidateBasicPage.getContent());
        candidateSearchResult.setAuthType(AuthTypeEnum.GUEST);
        candidateSearchResult.setCandidateBasicPage(candidateBasicPage);
        return RestResponseBuilder.buildSuccess(candidateSearchResult);
    }

    private ResponseEntity<ResponseData> searchByEmployer(@RequestBody CandidateSearchCommonDto candidateSearchCommonDto,
                                                          AuthUserData authUserData) throws Exception {
        List<AuthServicePackage> authServicePackages = authUserData.getAuthServicePackageList();
        CandidateSearchResult candidateSearchResult = new CandidateSearchResult();
        boolean isVerified = authUserDataService.verifySearch(candidateSearchCommonDto, authServicePackages);
        if (!isVerified) {
            LocationArea locationArea = locationAreaService.findById(candidateSearchCommonDto.getProvinceId());
            return RestResponseBuilder.buildAuthDeny(locationArea.getName());
        }
        Page<CandidateInfo> candidateBasicPage = handleSearch(candidateSearchCommonDto, authUserData.getUserId());
        candidateSearchResult.setAuthType(AuthTypeEnum.VIP_ACTIVE);
        candidateSearchResult.setCandidateBasicPage(candidateBasicPage);
        return RestResponseBuilder.buildSuccess(candidateSearchResult);
    }

    @RequestMapping(value = "/search")
    public ResponseEntity<ResponseData> search(@RequestBody CandidateSearchCommonDto candidateSearchCommonDto) {
        try {
            AuthUserData authUserData = authUserDataService.getUserData();
            LocationArea locationArea = locationAreaService.findById(candidateSearchCommonDto.getProvinceId());
            candidateSearchCommonDto.setProvinceName(locationArea.getName());
            boolean isVipAccount = authUserData != null && authUserData.isVipAccount();
            if (isVipAccount && authUserData.isActiveVipAccount()) {
                return searchByEmployer(candidateSearchCommonDto, authUserData);
            }
//            else if (isVipAccount) {
//                return RestResponseBuilder.buildAuthExpired(null);
//            }
            return searchByGuest(candidateSearchCommonDto);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/filter-by-id")
    public ResponseEntity<ResponseData> getListTop(@RequestParam("id") Long candidateId) {
        try {
            AuthUserData authUserData = authUserDataService.getUserData();
            List<Object[]> candidateObjList;
            List<CandidateInfo> candidateInfoList;
            if (authUserData == null || !authUserData.isActiveVipAccount()) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            Long userId = authUserData.getUserId();
            AuthLocation authLocation = authUserDataService.getAuthLocation(authUserData.getAuthServicePackageList());
            if (authLocation.getTypeMulti() == AuthLocation.TypeMulti.ALL) {
                candidateObjList = fbCandidateService.searchByCandidate(userId, candidateId);
            } else {
                List<Integer> locationIdList = new ArrayList<>();
                List<BaseChoice> locationBasicChoice = authLocation.getLocationChoiceList();
                for (BaseChoice baseChoice : locationBasicChoice) {
                    locationIdList.add(Integer.valueOf(baseChoice.getValue()));
                }
                candidateObjList = fbCandidateService.searchByCandidate(userId, candidateId, locationIdList);
            }
            candidateInfoList = CandidateHelper.parseCandidateAllInfo(candidateObjList, AuthTypeEnum.VIP_ACTIVE);
            updateJobToParent(candidateInfoList);
            return RestResponseBuilder.buildSuccess(candidateInfoList);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/save")
    public ResponseEntity<ResponseData> save(@RequestParam(value = "isSave") boolean isSave,
                                             @RequestParam(value = "candidateJobId") Long candidateJobId) {
        try {
            AuthUserData authUserData = authUserDataService.getUserData();
            if (authUserData == null || !authUserData.isActiveVipAccount()) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            Long userId = authUserData.getUserId();
            CustomerCandidateJobSaved customerCandidateJobSaved =
                    customerCandidateJobSavedService.findByCustomerUserIdAndAndCandidateJobId(userId, candidateJobId);
            if (isSave && customerCandidateJobSaved == null) {
                customerCandidateJobSaved = new CustomerCandidateJobSaved();
                customerCandidateJobSaved.setCustomerUserId(userId);
                customerCandidateJobSaved.setCandidateJobId(candidateJobId);
                customerCandidateJobSavedService.create(customerCandidateJobSaved);
            } else if (!isSave && customerCandidateJobSaved != null) {
                customerCandidateJobSavedService.delete(customerCandidateJobSaved);
            }
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildValidError(null);
        }
    }

    @Cacheable(value = {CacheConfig.TOTAL_CRAWL_CACHE_NAME})
    @RequestMapping(value = "/total-crawl")
    public ResponseEntity<ResponseData> getTotalCrawl() {
        log.info(CacheConfig.initMessageInfo, CacheConfig.TOTAL_CRAWL_CACHE_NAME, CacheConfig.DATE_FORMAT.format(new Date()));
        try {
            Date now = new Date();
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_MONTH, -7);
            Date sevenDayAgo = c.getTime();
            c.add(Calendar.DAY_OF_MONTH, -30);
            Date thirtyDayAgo = c.getTime();
            List<BigInteger> objects = fbCandidateService.getTotalCrawl(now, sevenDayAgo, thirtyDayAgo);
            BigInteger sevenDayAgoCount = objects.get(0);
            BigInteger thirtyDayAgoCount = objects.get(1);
            TotalCrawl totalCrawl = new TotalCrawl();
            totalCrawl.setAtTime(now);
            totalCrawl.setSevenDayAgoTotal(sevenDayAgoCount);
            totalCrawl.setThirtyDayAgoTotal(thirtyDayAgoCount);
            return RestResponseBuilder.buildSuccess(totalCrawl);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildValidError(null);
        }
    }
}