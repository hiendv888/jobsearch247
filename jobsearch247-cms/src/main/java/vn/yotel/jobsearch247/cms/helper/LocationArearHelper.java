package vn.yotel.jobsearch247.cms.helper;

import org.apache.commons.collections.CollectionUtils;
import vn.yotel.jobsearch247.cms.model.LocationAreaBase;
import vn.yotel.jobsearch247.cms.util.TypeConvert;

import java.util.ArrayList;
import java.util.List;

public class LocationArearHelper {
    public static List<LocationAreaBase> parseLocationArea(List<Object[]> objects) {
        if (CollectionUtils.isEmpty(objects)) {
            return new ArrayList<>();
        }

        List<LocationAreaBase> LocationAreaBaseList = new ArrayList<>();
        try {
            for (Object[] object : objects) {
                LocationAreaBase locationAreaBase = new LocationAreaBase();

                locationAreaBase.setId(TypeConvert.parseObj(object[0], Integer.class));
                locationAreaBase.setName(TypeConvert.parseObj(object[1], String.class));
                locationAreaBase.setParent(TypeConvert.parseObj(object[2], String.class));
                locationAreaBase.setTags(TypeConvert.parseObj(object[3], String.class));
                LocationAreaBaseList.add(locationAreaBase);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return LocationAreaBaseList;
    }
}
