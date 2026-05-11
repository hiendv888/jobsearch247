package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.FbGroupPostBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FbGroupPostHelper {
    public static List<FbGroupPostBase> parseFbGroupPost(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<FbGroupPostBase> fbGroupPostBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                FbGroupPostBase fbGroupPostBase = new FbGroupPostBase();

                fbGroupPostBase.setId(TypeConvert.parseObj(object[0], BigInteger.class));
                fbGroupPostBase.setFbGroupName(TypeConvert.parseObj(object[1], String.class));
                fbGroupPostBase.setFbPostCreatedDate(TypeConvert.parseObj(object[2], Timestamp.class));
                fbGroupPostBase.setPostAuthor(TypeConvert.parseObj(object[3], String.class));
                fbGroupPostBase.setPostAuthorUrl(TypeConvert.parseObj(object[4], String.class));
                fbGroupPostBase.setPostLink(TypeConvert.parseObj(object[5], String.class));
                fbGroupPostBase.setStatusScanCmt(TypeConvert.parseObj(object[6], Integer.class));
                fbGroupPostBase.setStatus(TypeConvert.parseObj(object[7], Integer.class));
                fbGroupPostBase.setJobTags(TypeConvert.parseObj(object[8], String.class));
                fbGroupPostBase.setLocationTags(TypeConvert.parseObj(object[9], String.class));
                fbGroupPostBase.setOrgTags(TypeConvert.parseObj(object[10], String.class));
                fbGroupPostBase.setSalaryTags(TypeConvert.parseObj(object[11], String.class));
                BigInteger jobId = TypeConvert.parseObj(object[12], BigInteger.class);
                fbGroupPostBase.setJobId(jobId == null ? null : jobId.longValue());
                fbGroupPostBase.setJobName(TypeConvert.parseObj(object[13], String.class));
                fbGroupPostBase.setLocationId(TypeConvert.parseObj(object[14], Integer.class));
                fbGroupPostBase.setLocationName(TypeConvert.parseObj(object[15], String.class));
                fbGroupPostBase.setPostContentSegment(TypeConvert.parseObj(object[16], String.class));
                fbGroupPostBase.setStatusSystemCheckPartner(TypeConvert.parseObj(object[17], Integer.class));
                fbGroupPostBase.setStatusDivisionPartner(TypeConvert.parseObj(object[18], Integer.class));
                fbGroupPostBase.setStatusDataProcessOfPartner(TypeConvert.parseObj(object[19], Integer.class));
                fbGroupPostBase.setFbGroupId(TypeConvert.parseObj(object[20], String.class));
                fbGroupPostBase.setLastTimeScanCmt(TypeConvert.parseObj(object[21], Timestamp.class));
                fbGroupPostBase.setFbPostId(TypeConvert.parseObj(object[22], BigInteger.class));
                fbGroupPostBaseList.add(fbGroupPostBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return fbGroupPostBaseList;
    }
}
