package vn.yotel.jobsearch247.core.service;

import vn.yotel.commons.bo.GenericBo;
import vn.yotel.jobsearch247.core.jpa.SalaryRange;

import java.util.List;

public interface SalaryRangeService extends GenericBo<SalaryRange, Long> {
    public List<SalaryRange> cacheFindAll();
}
