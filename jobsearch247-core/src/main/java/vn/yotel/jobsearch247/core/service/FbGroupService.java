package vn.yotel.jobsearch247.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.model.BaseChoice;

import java.util.Collection;
import java.util.List;

public interface FbGroupService extends GenericBo<FbGroup, Long> {

    void updateAll(Collection<FbGroup> fbGroupCollection);

    Page<FbGroup> getPage(String fbGroupId, Integer type, Integer status, Pageable pageable);

    FbGroup findOneByFbGroupId(String fbGroupId);

    List<FbGroup> getAllActiveGroup();

    List<FbGroup> getAllGroupAbleScanPost();

    List<FbGroup> getActiveGroupsByFbAccountScanId(Long fbAccountScanId);

    List<BaseChoice> getBaseChoice();
}
