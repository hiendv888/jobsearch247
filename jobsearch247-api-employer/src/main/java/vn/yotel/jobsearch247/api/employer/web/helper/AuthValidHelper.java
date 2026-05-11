package vn.yotel.jobsearch247.api.employer.web.helper;

import org.springframework.util.CollectionUtils;
import vn.yotel.jobsearch247.api.employer.web.model.AuthServicePackage;

import java.util.ArrayList;
import java.util.List;

public class AuthValidHelper {
    public static boolean validAuthLocation(List<Integer> locations, List<AuthServicePackage> authServicePackages) {
        if (CollectionUtils.isEmpty(locations) && CollectionUtils.isEmpty(authServicePackages)) {
            return true;
        }
        if ((CollectionUtils.isEmpty(locations) && !CollectionUtils.isEmpty(authServicePackages) ||
                CollectionUtils.isEmpty(authServicePackages) && !CollectionUtils.isEmpty(locations))) {
            return false;
        }
        if (locations.size() != authServicePackages.size()) {
            return false;
        }
        for (AuthServicePackage authServicePackage : authServicePackages) {
            if (!locations.contains(authServicePackage.getLocationId())) {
                return false;
            }
        }
        return true;
    }
}
