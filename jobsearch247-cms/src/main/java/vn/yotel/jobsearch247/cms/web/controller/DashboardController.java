package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import vn.yotel.jobsearch247.core.service.FbCandidateService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;

import java.util.Date;

@Controller
@RequestMapping(value = "/dashboard")
@Slf4j
public class DashboardController {

    @Autowired
    private FbCandidateService fbCandidateService;

    @Autowired
    private FbGroupPostService fbGroupPostService;

    @RequestMapping(value = {"", "/", "/overview.html"}, method = RequestMethod.GET)
    public String overview(Model model) {
        try {
            Date startOfDay = new DateTime().withTimeAtStartOfDay().toDate();
            
            long newCandidatesToday = fbCandidateService.countNewCandidates(startOfDay);
            long newPostsToday = fbGroupPostService.countNewPosts(startOfDay);
            
            model.addAttribute("newCandidatesToday", newCandidatesToday);
            model.addAttribute("newPostsToday", newPostsToday);
            
            return "dashboard/overview";
        } catch (Exception e) {
            log.error("Error loading dashboard overview", e);
            return "500";
        }
    }
}
