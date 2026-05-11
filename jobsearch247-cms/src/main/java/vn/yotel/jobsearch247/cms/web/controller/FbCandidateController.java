package vn.yotel.jobsearch247.cms.web.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.cms.helper.CandidateJobHelper;
import vn.yotel.jobsearch247.cms.model.BaseChoice;
import vn.yotel.jobsearch247.core.jpa.CandidateJobView;
import vn.yotel.jobsearch247.core.jpa.FbCandidate;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.jpa.LocationArea;
import vn.yotel.jobsearch247.core.service.CandidateJobService;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.JobService;
import vn.yotel.jobsearch247.core.service.LocationAreaService;

import javax.persistence.Cacheable;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping(value = "/fb-candidate")
@Slf4j
public class FbCandidateController {

    @Autowired
    private FbCandidateService fbCandidateService;

    @RequestMapping ( value = "/list", method = RequestMethod.GET)
    public String listFbCandidate(Model model, Pageable pageable) {
        try {
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<FbCandidate> pageFbCandidate = fbCandidateService.getPage(_pageable);
            model.addAttribute("pageFbCandidate", pageFbCandidate);
            return "FbCandidate/list";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }


}
