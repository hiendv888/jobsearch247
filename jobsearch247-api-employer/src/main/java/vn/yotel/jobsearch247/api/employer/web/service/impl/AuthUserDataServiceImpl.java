package vn.yotel.jobsearch247.api.employer.web.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.model.AuthLocation;
import vn.yotel.jobsearch247.api.employer.web.model.AuthServicePackage;
import vn.yotel.jobsearch247.api.employer.web.model.AuthUserData;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CandidateSearchCommonDto;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;
import vn.yotel.jobsearch247.api.employer.web.service.AuthUserDataService;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.model.LocationBasic;
import vn.yotel.jobsearch247.core.service.CustomerServicePackageService;
import vn.yotel.jobsearch247.core.service.LocationAreaService;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;

@Service("authServicePackageService")
public class AuthUserDataServiceImpl implements AuthUserDataService {
    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private AuthEmployerService authEmployerService;

    @Autowired
    private CustomerServicePackageService customerServicePackageService;

    @Autowired
    private LocationAreaService locationAreaService;

    @Autowired
    private LocationAreaCacheServiceImpl locationAreaCacheService;

    @Override
    public boolean isServicePackageAll(AuthServicePackage authServicePackage) {
        return authServicePackage.getServicePackageId().equals(ServicePackage.ServicePackageType.ALL.servicePackageId());
    }

    private List<AuthServicePackage> parseFromCustomerServicePackageResult(List<Object[]> results) throws Exception {
        List<AuthServicePackage> authServicePackageList = new ArrayList<>();
        if (CollectionUtils.isEmpty(results)) {
            return authServicePackageList;
        }
        for (Object[] result : results) {
            AuthServicePackage authServicePackage = new AuthServicePackage();
            authServicePackage.setServicePackageId(TypeConvert.parseObj(result[0], BigInteger.class));
            authServicePackage.setLocationId(TypeConvert.parseObj(result[1], Integer.class));
            authServicePackage.setLocationName(TypeConvert.parseObj(result[2], String.class));
            Timestamp expiredTime = TypeConvert.parseObj(result[4], Timestamp.class);
            Timestamp now = new Timestamp(new Date().getTime());
            if (now.compareTo(expiredTime) < 0) {
                authServicePackage.setActive(true);
            } else {
                authServicePackage.setActive(false);
            }
            authServicePackageList.add(authServicePackage);
        }
        return authServicePackageList;
    }

    @Override
    public List<AuthServicePackage> getListServicePackage(AuthEmployer authUser) throws Exception {
        if (authUser == null) {
            return null;
        }
        List<Object[]> listCustomerServicePackage = customerServicePackageService.
                getListByCustomerUserIdAndStatus(authUser.getId(), CustomerServicePackage.Status.ACTIVE.value());
        return parseFromCustomerServicePackageResult(listCustomerServicePackage);
    }

    @Override
    public List<AuthServicePackage> getListServicePackage() throws Exception {
        Optional<String> userNameOpt = authenticationFacade.getName();
        if (userNameOpt.isPresent()) {
            AuthEmployer authUser = authEmployerService.findByUsername(userNameOpt.get());
            return getListServicePackage(authUser);
        }
        return null;
    }

    @Override
    public AuthUserData getUserData(AuthEmployer authUser) throws Exception {
        if (authUser == null) {
            return null;
        }
        List<AuthServicePackage> authServicePackages = getListServicePackage(authUser);
        AuthUserData authUserData = new AuthUserData();
        authUserData.setUserId(authUser.getId());
        authUserData.setUserName(authUser.getUsername());
        authUserData.setAuthServicePackageList(authServicePackages);
        authUserData.setVipAccount(isVipAccount(authServicePackages));
        authUserData.setActiveVipAccount(isActiveVipAccount(authServicePackages));
//        authUserData.normalizeUserName();
        return authUserData;
    }

    @Override
    public AuthUserData getUserData() throws Exception {
        Optional<String> userNameOpt = authenticationFacade.getName();
        if (userNameOpt.isPresent()) {
            AuthEmployer authUser = authEmployerService.findByUsername(userNameOpt.get());
            return getUserData(authUser);
        }
        return null;
    }

    @Override
    public AuthLocation getAuthLocation(List<AuthServicePackage> authServicePackageList) throws Exception {
        AuthLocation authLocation = new AuthLocation();
        boolean hasServicePackageAll = false;
        Map<Integer, Integer> provinceIdMap = new HashMap<>();
        for (AuthServicePackage authServicePackage : authServicePackageList) {
            if (!authServicePackage.isActive()) {
                continue;
            }
            if (isServicePackageAll(authServicePackage)) {
                hasServicePackageAll = true;
                break;
            }
            Integer locationId = authServicePackage.getLocationId();
            provinceIdMap.put(locationId, locationId);
        }
        if (hasServicePackageAll) {
            authLocation.setTypeMulti(AuthLocation.TypeMulti.ALL);
        } else {
            authLocation.setTypeMulti(AuthLocation.TypeMulti.NOT_ALL);
            List<LocationBasic> locationBasics = locationAreaCacheService.getListBasicLocation();
            BaseChoiceHelper.BaseChoiceFilter<LocationBasic> parentFilter = locationBasic ->
                    provinceIdMap.containsValue(Integer.valueOf(locationBasic.getValue())) || provinceIdMap.containsValue(locationBasic.getParentId());
            List<BaseChoice> districtChoices = BaseChoiceHelper.filter(locationBasics, parentFilter);
            authLocation.setLocationChoiceList(districtChoices);
        }
        return authLocation;
    }

    @Override
    public boolean verifySearch(CandidateSearchCommonDto candidateSearchCommonDto,
                                List<AuthServicePackage> authServicePackages) {
        if (candidateSearchCommonDto == null) {
            return false;
        }
        Integer districtId = candidateSearchCommonDto.getDistrictId();
        Integer provinceId = candidateSearchCommonDto.getProvinceId();
        if (provinceId == null && districtId == null) {
            return false;
        }

        if (districtId == null) {
            for (AuthServicePackage authServicePackage : authServicePackages) {
                if (authServicePackage.isActive() && (isServicePackageAll(authServicePackage) ||
                        provinceId.equals(authServicePackage.getLocationId()))) {
                    return true;
                }
            }
            return false;
        }


        LocationArea district = locationAreaService.findById(districtId);
        if (district == null || district.getParentId() == null) {
            return false;
        }
        Integer provinceIdTarget = district.getParentId();
        for (AuthServicePackage authServicePackage : authServicePackages) {
            if (authServicePackage.isActive() && (isServicePackageAll(authServicePackage) ||
                    provinceIdTarget.equals(authServicePackage.getLocationId()))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isVipAccount(List<AuthServicePackage> authServicePackages) {
        return !CollectionUtils.isEmpty(authServicePackages);
    }

    @Override
    public boolean isActiveVipAccount(List<AuthServicePackage> authServicePackages) {
        if (!isVipAccount(authServicePackages)) {
            return false;
        }
        for (AuthServicePackage authServicePackage : authServicePackages) {
            if (authServicePackage.isActive()) {
                return true;
            }
        }
        return false;
    }
}
