package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.model.AuthServicePackage;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.service.AuthUserDataService;
import vn.yotel.jobsearch247.api.employer.web.service.impl.LocationAreaCacheServiceImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.model.LocationBasic;
import vn.yotel.jobsearch247.core.service.LocationAreaService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/location")
@Slf4j
public class LocationAreaController {
    @Autowired
    private LocationAreaService locationAreaService;

    @Autowired
    private LocationAreaCacheServiceImpl locationAreaCacheService;

    @Autowired
    private AuthUserDataService authUserDataService;

    private List<Integer> getShowAblePotentialId() {
        List<Integer> potentialIds = new ArrayList<>();
        LocationArea.PotentialLevel potentialLevel[] = LocationArea.PotentialLevel.values();
        for (LocationArea.PotentialLevel p : potentialLevel) {
            if (p.isShowAble()) {
                potentialIds.add(p.id());
            }
        }
        return potentialIds;
    }

    public List<BaseChoice> getListFirstPotential() throws Exception {
        List<LocationArea> firstPotentialLocation = locationAreaService.findBy(null, getShowAblePotentialId(), null);
        BaseChoiceHelper.BaseChoiceMapper<BaseChoice, LocationArea> locationChoiceMapper = source -> {
            BaseChoice locationChoice = new BaseChoice();
            locationChoice.setValue(source.getId().toString());
            locationChoice.setLabel(source.getName());
            return locationChoice;
        };
        List<BaseChoice> firstPotentialChoices = BaseChoiceHelper.buildList(firstPotentialLocation, locationChoiceMapper);
        return firstPotentialChoices;
    }

    @RequestMapping(value = "/province")
    public ResponseEntity<ResponseData> getProvinceByAuthor() {
        Map<String, Object> responseData = new HashMap<>();
        try {
            List<BaseChoice> firstPotentialLocationChoices = getListFirstPotential();
            List<AuthServicePackage> authServicePackages = authUserDataService.getListServicePackage();
            responseData.put("firstPotentialChoices", firstPotentialLocationChoices);
            responseData.put("authServicePackages", authServicePackages);

            return RestResponseBuilder.buildSuccess(responseData);
        } catch (Exception ex) {
            log.error("", ex);
            ex.printStackTrace();
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/district")
    public ResponseEntity<ResponseData> getListDistrict(@RequestParam(value = "provinceId") Integer provinceId) {
        try {
            List<LocationBasic> locationBasics = locationAreaCacheService.getListBasicLocation();
            BaseChoiceHelper.BaseChoiceFilter parentFilter = locationBasic -> {
                return provinceId.equals(((LocationBasic) locationBasic).getParentId());
            };
            List<BaseChoice> districtChoices = BaseChoiceHelper.filter(locationBasics, parentFilter);
            return RestResponseBuilder.buildSuccess(districtChoices);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}