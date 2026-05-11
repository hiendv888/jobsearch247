package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.config.CacheConfig;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.core.helper.BaseChoiceHelper;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.service.JobService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/job")
public class JobController {
    @Autowired
    private JobService jobService;

    @Cacheable(value = {CacheConfig.LIST_JOB})
    @RequestMapping(value = "/")
    public ResponseEntity<ResponseData> getListJob() {
        try {
            List<Object[]> baseChoiceList = jobService.getListForChoices();
            List<BaseChoice> jobChoices = BaseChoiceHelper.buildList(baseChoiceList);
            return RestResponseBuilder.buildSuccess(jobChoices);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}

