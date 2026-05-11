package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.CandidateJobBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import javax.persistence.Id;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CandidateJobHelper {
    public static List<CandidateJobBase> parseCandidateJob(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<CandidateJobBase> candidateJobBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                CandidateJobBase candidateJobBase = new CandidateJobBase();

                BigInteger id = TypeConvert.parseObj(object[0], BigInteger.class );
                candidateJobBase.setId( id == null ? null : id.longValue());
                candidateJobBase.setFbName(TypeConvert.parseObj(object[1], String.class));
                candidateJobBase.setFbUid(TypeConvert.parseObj(object[2], String.class));
                candidateJobBase.setJobId(TypeConvert.parseObj(object[3], BigInteger.class ));
                candidateJobBase.setJobName(TypeConvert.parseObj(object[4], String.class));
                candidateJobBase.setLocationId(TypeConvert.parseObj(object[5], Integer.class));
                candidateJobBase.setLocationName(TypeConvert.parseObj(object[6], String.class ));
                candidateJobBase.setFbUrl(TypeConvert.parseObj(object[7], String.class ));
                candidateJobBase.setFbPostId(TypeConvert.parseObj(object[8], String.class ));
                candidateJobBase.setCreatedTime(TypeConvert.parseObj(object[9], Timestamp.class));
                candidateJobBase.setStatus(TypeConvert.parseObj(object[10], Integer.class));
                candidateJobBase.setFoundFrom(TypeConvert.parseObj(object[11], Integer.class));

                candidateJobBaseList.add(candidateJobBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return candidateJobBaseList;
    }

}
