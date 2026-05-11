package vn.yotel.jobsearch247.cms.helper;

import jnr.ffi.annotations.In;
import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.PartnerBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class PartnerHelper {
    public static List<PartnerBase> parsePartner(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<PartnerBase> partnerBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                PartnerBase partnerBase = new PartnerBase();
                partnerBase.setPartnerId(TypeConvert.parseObj(object[0], BigInteger.class ));
                partnerBase.setName(TypeConvert.parseObj(object[1], String.class ));
                partnerBase.setFinish(TypeConvert.parseObj(object[2], BigDecimal.class));
                partnerBase.setNotFinish(TypeConvert.parseObj(object[3], BigDecimal.class));
                partnerBase.setFail(TypeConvert.parseObj(object[4], BigDecimal.class));

                partnerBaseList.add(partnerBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return partnerBaseList;
    }
}
