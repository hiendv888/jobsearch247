package vn.yotel.jobsearch247.core.helper;

import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.ServicePackageDurationType;
import vn.yotel.jobsearch247.core.model.ServicePackageItem;
import vn.yotel.jobsearch247.core.model.ServicePackageModel;

import java.util.ArrayList;
import java.util.List;

public class ServicePackageHelper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static ServicePackageModel parseFromDataResult(ServicePackage servicePackage) throws Exception {
        if (servicePackage == null) {
            return null;
        }
        ServicePackageModel servicePackageModel = new ServicePackageModel();
        BeanUtils.copyProperties(servicePackage, servicePackageModel);
        if (!StringUtils.isEmpty(servicePackage.getItems())) {
            List<ServicePackageItem> servicePackageItems = objectMapper.
                    readValue(servicePackage.getItems(), objectMapper.getTypeFactory().constructCollectionType(List.class, ServicePackageItem.class));
            for (ServicePackageItem servicePackageItem : servicePackageItems) {
                if (servicePackageItem.isPriceTotal()) {
                    servicePackageItem.setTotalPrice(servicePackageItem.getPrice());
                } else {
                    servicePackageItem.setTotalPrice(servicePackageItem.getDuration() * servicePackageItem.getPrice());
                }
            }
            servicePackageModel.setServicePackageItems(servicePackageItems);
        }
        return servicePackageModel;
    }

    public static List<ServicePackageDurationType> getListDurationType(boolean isRealType) {
        List<ServicePackageDurationType> servicePackageDurationTypes = new ArrayList<>();
        if (isRealType) {
            ServicePackage.RealDurationType[] realDurationTypes = ServicePackage.RealDurationType.values();
            for (ServicePackage.RealDurationType realDurationTypeEnum : realDurationTypes) {
                ServicePackageDurationType durationTypeObj = new ServicePackageDurationType();
                durationTypeObj.setName(realDurationTypeEnum.name());
                BeanUtils.copyProperties(realDurationTypeEnum, durationTypeObj);
                servicePackageDurationTypes.add(durationTypeObj);
            }
        } else {
            ServicePackage.TryDurationType[] tryDurationTypes = ServicePackage.TryDurationType.values();
            for (ServicePackage.TryDurationType tryDurationTypeEnum : tryDurationTypes) {
                ServicePackageDurationType durationTypeObj = new ServicePackageDurationType();
                durationTypeObj.setName(tryDurationTypeEnum.name());
                BeanUtils.copyProperties(tryDurationTypeEnum, durationTypeObj);
                servicePackageDurationTypes.add(durationTypeObj);
            }
        }

        return servicePackageDurationTypes;
    }

    public static List<ServicePackageModel> parseFromDataResults(List<ServicePackage> servicePackages) throws Exception {
        List<ServicePackageModel> servicePackageModels = new ArrayList<>();
        if (CollectionUtils.isEmpty(servicePackages)) {
            return servicePackageModels;
        }
        for (ServicePackage servicePackage : servicePackages) {
            ServicePackageModel servicePackageModel = parseFromDataResult(servicePackage);
            servicePackageModels.add(servicePackageModel);
        }
        return servicePackageModels;
    }

    public static ServicePackageItem filterByServicePackageIdAndCode(List<ServicePackage> servicePackages, Long servicePackageId, String code) throws Exception {
        if (CollectionUtils.isEmpty(servicePackages)) {
            return null;
        }
        List<ServicePackageModel> servicePackageModels = vn.yotel.jobsearch247.core.helper.ServicePackageHelper.parseFromDataResults(servicePackages);
        ServicePackageModel servicePackageModelTarget = null;
        for (ServicePackageModel servicePackageModel : servicePackageModels) {
            if (servicePackageModel.getId().equals(servicePackageId)) {
                servicePackageModelTarget = servicePackageModel;
            }
        }
        if (servicePackageModelTarget == null) {
            return null;
        }
        for (ServicePackageItem servicePackageItem : servicePackageModelTarget.getServicePackageItems()) {
            if (servicePackageItem.getCode().equals(code)) {
                return servicePackageItem;
            }
        }
        return null;
    }
}
