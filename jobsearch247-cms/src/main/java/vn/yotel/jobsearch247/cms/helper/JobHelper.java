package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.JobBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JobHelper {
    public static List<JobBase> parseJob(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<JobBase> jobBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                JobBase jobBase = new JobBase();

                BigInteger id = TypeConvert.parseObj(object[0], BigInteger.class );
                jobBase.setId( id == null ? null : id.longValue());
                jobBase.setName(TypeConvert.parseObj(object[1], String.class));
                jobBase.setInfor(TypeConvert.parseObj(object[2], String.class));
                jobBase.setCreatedTime(TypeConvert.parseObj(object[3], Timestamp.class));
                jobBase.setRelated_tags(TypeConvert.parseObj(object[4], String.class));
                jobBase.setStatus(TypeConvert.parseObj(object[5], Integer.class));
                BigInteger parentId = TypeConvert.parseObj(object[6], BigInteger.class );
                jobBase.setParentId( parentId == null ? null : parentId.longValue());
                String parentName = TypeConvert.parseObj(object[7], String.class);
                jobBase.setParentName((parentName == null ? " " : parentName));

                jobBaseList.add(jobBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return jobBaseList;
    }
}
