package vn.yotel.jobsearch247.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import vn.yotel.commons.bo.impl.GenericBoImpl;
import vn.yotel.jobsearch247.core.jpa.SalaryRange;
import vn.yotel.jobsearch247.core.repository.SalaryRangeRepo;
import vn.yotel.jobsearch247.core.service.SalaryRangeService;

import javax.annotation.Resource;
import java.util.List;

@Service(value = "salaryRangeService")
public class SalaryRangeServiceImpl extends GenericBoImpl<SalaryRange, Long> implements SalaryRangeService {
    Logger logger = LoggerFactory.getLogger(FbGroupServiceImpl.class);

    @Resource
    private SalaryRangeRepo salaryRangeRepo;

    @Override
    public SalaryRangeRepo getDAO() {
        return salaryRangeRepo;
    }

    @Override
    @Cacheable("listSalaryRange")
    public List<SalaryRange> cacheFindAll() {
        return findAll();
    }
}


