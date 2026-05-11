package vn.yotel.jobsearch247.core.service.impl;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.repository.FbGroupRepo;
import vn.yotel.jobsearch247.core.service.FbGroupService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Service(value = "fbGroupService")
public class FbGroupServiceImpl extends GenericBoImpl<FbGroup, Long> implements FbGroupService {
    Logger logger = LoggerFactory.getLogger(FbGroupServiceImpl.class);

    @Resource FbGroupRepo fbGroupRepo;
    @Resource SysParamService sysParamService;

    @Override
    public List<BaseChoice> getBaseChoice() {
        List<Object[]> objects = fbGroupRepo.getBaseChoice();
        return BaseChoiceHelper.buildList(objects);
    }

    @Override
    public FbGroupRepo getDAO() {
        return fbGroupRepo;
    }

    @Override
    public void updateAll(Collection<FbGroup> fbGroupCollection) {
        fbGroupRepo.save(fbGroupCollection);
    }

    @Override
    public Page<FbGroup> getPage(String fbGroupId, Integer type, Integer status, Pageable pageable) {
        return fbGroupRepo.getPage(fbGroupId, type, status, pageable);
    }

    @Override
    public FbGroup findOneByFbGroupId(String fbGroupId) {
        return fbGroupRepo.getByFbGroupId(fbGroupId);
    }

    @Override
    public List<FbGroup> getAllActiveGroup() {
        return fbGroupRepo.getAllActiveGroup();
    }

    @Override
    public List<FbGroup> getAllGroupAbleScanPost() {
        DateTime now = new DateTime();
        Integer minutesBetweenScans1Post = sysParamService.getAsLong("_MINUTES_BETWEEN_SCANS_1_GROUP_", 180l).intValue();
        Date lastScanPostFrom = now.minusMinutes(minutesBetweenScans1Post).toDate();
        return fbGroupRepo.getAllGroupAbleScanPost(lastScanPostFrom);
    }

    @Override
    public List<FbGroup> getActiveGroupsByFbAccountScanId(Long fbAccountScanId) {
        return fbGroupRepo.getActiveGroupsByFbAccountScanId(fbAccountScanId);
    }
}
