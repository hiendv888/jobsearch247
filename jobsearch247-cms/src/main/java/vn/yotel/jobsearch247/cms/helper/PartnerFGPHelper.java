package vn.yotel.jobsearch247.cms.helper;


import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import vn.yotel.jobsearch247.cms.model.PartnerFGPBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PartnerFGPHelper {
    public static List<PartnerFGPBase> parseFbGroupPost(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<PartnerFGPBase> partnerFGPBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                PartnerFGPBase partnerFGPBase = new PartnerFGPBase();

                partnerFGPBase.setId(TypeConvert.parseObj(object[0], BigInteger.class));
                partnerFGPBase.setAdminId(TypeConvert.parseObj(object[1], BigInteger.class));
                partnerFGPBase.setAdminName(TypeConvert.parseObj(object[2], String.class));
                partnerFGPBase.setPartnerId(TypeConvert.parseObj(object[3], BigInteger.class));
                partnerFGPBase.setPartnerName(TypeConvert.parseObj(object[4], String.class));
                partnerFGPBase.setFbGroupPostId(TypeConvert.parseObj(object[5], BigInteger.class));
                partnerFGPBase.setCandidateJobId(TypeConvert.parseObj(object[6], BigInteger.class));
                partnerFGPBase.setType(TypeConvert.parseObj(object[7], Integer.class));
                partnerFGPBase.setStatus(TypeConvert.parseObj(object[8], Integer.class));
                partnerFGPBase.setCreatedDate(TypeConvert.parseObj(object[9], Timestamp.class));
                partnerFGPBase.setFbPostId(TypeConvert.parseObj(object[10], BigInteger.class));

                partnerFGPBaseList.add(partnerFGPBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return partnerFGPBaseList;
    }
}
