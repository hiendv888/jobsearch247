package vn.yotel.jobsearch247.api.employer.web.helper;

import org.springframework.util.CollectionUtils;
import vn.yotel.jobsearch247.api.employer.web.model.ServicePackageByDuration;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.ServicePackageItem;
import vn.yotel.jobsearch247.core.model.ServicePackageModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ServicePackageHelper {
    public static List<ServicePackageByDuration> parseFromDataResults(List<ServicePackage> servicePackages) throws Exception {
        List<ServicePackageByDuration> servicePackageByDurations = new ArrayList<>();
        if (CollectionUtils.isEmpty(servicePackages)) {
            return servicePackageByDurations;
        }

        List<ServicePackageModel> servicePackageModels = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.parseFromDataResults(servicePackages);

        Map<Integer, List<ServicePackageItem>> durationMap = new LinkedHashMap<>();
        ServicePackage.RealDurationType[] realDurationTypes = ServicePackage.RealDurationType.values();
        for (ServicePackage.RealDurationType realDurationTypeEnum : realDurationTypes) {
            durationMap.put(realDurationTypeEnum.getNumber(), new ArrayList<>());
        }
        for (ServicePackageModel servicePackageModel : servicePackageModels) {
            List<ServicePackageItem> servicePackageItems = servicePackageModel.getServicePackageItems();
            if (CollectionUtils.isEmpty(servicePackageItems)) {
                continue;
            }
            Long servicePackageId = servicePackageModel.getId();
            Integer locationId = servicePackageModel.getLocationId();
            String locationName = servicePackageModel.getLocationName();
            ServicePackageItem first = servicePackageItems.get(0);
            for (ServicePackageItem servicePackageItem : servicePackageItems) {
                if (!servicePackageItem.getDuration().equals(ServicePackage.RealDurationType.ONE_MONTHS.getNumber())) {
                    servicePackageItem.setSaleBasic((int) Math.round((double) first.getPrice() / first.getDuration() * servicePackageItem.getDuration() -
                            servicePackageItem.getPrice()));
                }
                List<ServicePackageItem> packageItemsByDuration = durationMap.get(servicePackageItem.getDuration());
                servicePackageItem.setServicePackageId(servicePackageId);
                servicePackageItem.setLocationId(locationId);
                servicePackageItem.setLocationName(locationName);
                packageItemsByDuration.add(servicePackageItem);
            }
        }

        for (Integer duration : durationMap.keySet()) {
            ServicePackageByDuration servicePackageByDuration = new ServicePackageByDuration();
            servicePackageByDuration.setDuration(duration);
            servicePackageByDuration.setServicePackageItems(durationMap.get(duration));
            servicePackageByDurations.add(servicePackageByDuration);
        }
        return servicePackageByDurations;
    }
}
