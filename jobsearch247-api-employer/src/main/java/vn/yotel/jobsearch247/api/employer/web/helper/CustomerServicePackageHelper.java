package vn.yotel.jobsearch247.api.employer.web.helper;

import org.springframework.util.CollectionUtils;
import vn.yotel.jobsearch247.api.employer.web.model.CustomerServicePackageDetail;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CustomerServicePackageHelper {
    public static List<CustomerServicePackageDetail> parseToListDetail(List<Object[]> results) throws Exception {
        List<CustomerServicePackageDetail> servicePackageDetails = new ArrayList<>();
        if (CollectionUtils.isEmpty(results)) {
            return servicePackageDetails;
        }
        for (Object[] result : results) {
            CustomerServicePackageDetail servicePackageDetail = new CustomerServicePackageDetail();
            servicePackageDetail.setId(TypeConvert.parseObj(result[0], BigInteger.class));
            servicePackageDetail.setLocationId(TypeConvert.parseObj(result[1], Integer.class));
            servicePackageDetail.setLocationName(TypeConvert.parseObj(result[2], String.class));
            servicePackageDetail.setLastRegister(TypeConvert.parseObj(result[3], Timestamp.class));
            servicePackageDetail.setExpired(TypeConvert.parseObj(result[4], Timestamp.class));
            servicePackageDetail.setStatusActive(TypeConvert.parseObj(result[5], Integer.class));
            setupDetailStatus(servicePackageDetail);
            servicePackageDetails.add(servicePackageDetail);
        }
        return servicePackageDetails;
    }

    private static void setupDetailStatus(CustomerServicePackageDetail servicePackageDetail) {
        CustomerServicePackageDetail.Status status;
        Timestamp now = new Timestamp(new Date().getTime());
        if (CustomerServicePackage.Status.INACTIVE.value().equals(servicePackageDetail.getStatusActive())) {
            status = CustomerServicePackageDetail.Status.INACTIVE;
        } else if (now.compareTo(servicePackageDetail.getExpired()) > 0) {
            status = CustomerServicePackageDetail.Status.EXPIRED;
        } else {
            status = CustomerServicePackageDetail.Status.ACTIVE;
        }
        servicePackageDetail.setStatusResultCode(status.code());
        servicePackageDetail.setStatusResultInfo(status.info());
    }
}
