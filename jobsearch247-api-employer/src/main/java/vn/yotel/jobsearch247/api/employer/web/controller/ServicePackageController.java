package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.helper.ServicePackageHelper;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.model.ServicePackageByDuration;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.ServicePackageDurationType;
import vn.yotel.jobsearch247.core.model.ServicePackageItem;
import vn.yotel.jobsearch247.core.model.ServicePackageModel;
import vn.yotel.jobsearch247.core.service.ServicePackageService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/service-package")
public class ServicePackageController {
    @Autowired
    ServicePackageService servicePackageService;

    private List<ServicePackageModel> groupByPrice(List<ServicePackageModel> servicePackageModels) {
        Map<Integer, List<ServicePackageModel>> groupMappings = new HashMap<>();
        for(ServicePackageModel servicePackageModel : servicePackageModels) {
            int priceTotal = 0;
            List<ServicePackageItem> servicePackageItems = servicePackageModel.getServicePackageItems();
            for(ServicePackageItem servicePackageItem : servicePackageItems) {
                priceTotal += servicePackageItem.getPrice();
            }
            if(groupMappings.containsKey(priceTotal)) {
                groupMappings.get(priceTotal).add(servicePackageModel);
            } else {
                List<ServicePackageModel> servicePackageModelGroup = new ArrayList<>();
                servicePackageModelGroup.add(servicePackageModel);
                groupMappings.put(priceTotal, servicePackageModelGroup);
            }

        }
        List<ServicePackageModel> results = new ArrayList<>();
        groupMappings.forEach((key, value) -> {
            ServicePackageModel firstServicePackageModel = value.get(0);
            int size = value.size();
            for(int index = 1; index < size; index ++) {
                firstServicePackageModel.setLocationName(firstServicePackageModel.getLocationName() + "," +  value.get(index).getLocationName());
            }
            results.add(firstServicePackageModel);
        });
        return results;
    }

    @RequestMapping(value = "/")
    public ResponseEntity<ResponseData> getList() {
        try {
            Map<String, Object> mapResponse = new HashMap<>();
            List<ServicePackage> servicePackages = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            List<ServicePackageModel> servicePackageModels = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.parseFromDataResults(servicePackages);
            mapResponse.put("items", groupByPrice(servicePackageModels));
            mapResponse.put("columns", vn.yotel.jobsearch247.core.helper.ServicePackageHelper.getListDurationType(true));
            return RestResponseBuilder.buildSuccess(mapResponse);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/by-duration")
    public ResponseEntity<ResponseData> getListByDuration() {
        try {
            Map<String, Object> response = new HashMap<>();
            List<ServicePackageDurationType> servicePackageDurationTypes = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.getListDurationType(true);
            List<ServicePackage> servicePackages = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            List<ServicePackageByDuration> servicePackageByDurations = ServicePackageHelper.parseFromDataResults(servicePackages);
            response.put("servicePackageDurationTypes", servicePackageDurationTypes);
            response.put("defaultIndexSelected", servicePackageDurationTypes);
            response.put("servicePackageByDurations", servicePackageByDurations);
            return RestResponseBuilder.buildSuccess(response);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}
