package vn.yotel.jobsearch247.api.employer.web.service;

import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.model.AuthLocation;
import vn.yotel.jobsearch247.api.employer.web.model.AuthServicePackage;
import vn.yotel.jobsearch247.api.employer.web.model.AuthUserData;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CandidateSearchCommonDto;

import java.util.List;

public interface AuthUserDataService {
    boolean isServicePackageAll(AuthServicePackage authServicePackage);

    List<AuthServicePackage> getListServicePackage() throws Exception;

    List<AuthServicePackage> getListServicePackage(AuthEmployer authUser) throws Exception;

    AuthUserData getUserData() throws Exception;

    AuthUserData getUserData(AuthEmployer authUser) throws Exception;

    boolean verifySearch(CandidateSearchCommonDto candidateSearchCommonDto, List<AuthServicePackage> authServicePackages) throws Exception;

    boolean isVipAccount(List<AuthServicePackage> authServicePackages);

    boolean isActiveVipAccount(List<AuthServicePackage> authServicePackages);

    AuthLocation getAuthLocation(List<AuthServicePackage> authServicePackageList) throws Exception;
}