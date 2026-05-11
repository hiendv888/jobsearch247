package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.ServicePackageTransactionBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ServicePackageTransactionHelper {

    public static List<ServicePackageTransactionBase> parseServicePackageTransaction(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<ServicePackageTransactionBase> sptbList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                ServicePackageTransactionBase sptb = new ServicePackageTransactionBase();

                sptb.setId(TypeConvert.parseObj(object[0], BigInteger.class));
                sptb.setPhoneNumber(TypeConvert.parseObj(object[1], String.class));
                sptb.setServicePackageCode(TypeConvert.parseObj(object[2], String.class));
                sptb.setServicePackageCost(TypeConvert.parseObj(object[3], Integer.class));
                sptb.setLocationName(TypeConvert.parseObj(object[4], String.class));
                sptb.setCreatedTime(TypeConvert.parseObj(object[5], Timestamp.class));
                sptbList.add(sptb);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return sptbList;
    }
}
