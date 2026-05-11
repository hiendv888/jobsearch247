package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.CustomerServicePackageBase;
import vn.yotel.jobsearch247.core.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CustomerServicePackageHelper {
    public static List<CustomerServicePackageBase> parseCustomerServicePackage(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<CustomerServicePackageBase> CustomerServicePackageBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                CustomerServicePackageBase customerServicePackageBase = new CustomerServicePackageBase();

                BigInteger id = TypeConvert.parseObj(object[0], BigInteger.class );
                customerServicePackageBase.setUserId(TypeConvert.parseObj(object[1], BigInteger.class));
                customerServicePackageBase.setFullName(TypeConvert.parseObj(object[2], String.class));
                customerServicePackageBase.setPhoneNumber(TypeConvert.parseObj(object[3], String.class));
                customerServicePackageBase.setLocationName(TypeConvert.parseObj(object[4], String.class));
                customerServicePackageBase.setLastRegister(TypeConvert.parseObj(object[5], Timestamp.class));
                customerServicePackageBase.setExpiredTime(TypeConvert.parseObj(object[6], Timestamp.class));
                customerServicePackageBase.setStatus(TypeConvert.parseObj(object[4], String.class));

                CustomerServicePackageBaseList.add(customerServicePackageBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return CustomerServicePackageBaseList;
    }
}
