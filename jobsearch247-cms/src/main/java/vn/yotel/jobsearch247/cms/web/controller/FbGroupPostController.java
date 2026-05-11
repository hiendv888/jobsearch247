package vn.yotel.jobsearch247.cms.web.controller;

import jnr.ffi.Struct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.cms.helper.FbGroupPostHelper;
import vn.yotel.jobsearch247.cms.model.FbGroupPostBase;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
import vn.yotel.jobsearch247.core.service.CandidateJobService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.PartnerFGPService;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "fb-group-post")
@Slf4j
public class FbGroupPostController {
    @Autowired
    private FbGroupPostService fbGroupPostService;

    @Autowired
    private PartnerFGPService partnerFGPService;

    @Autowired
    private CandidateJobService candidateJobService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public String FbGroupPostList(@RequestParam(value = "from_date", required = false) String _fromDate,
                                  @RequestParam(value = "to_date", required = false) String _toDate,
                                  Model model, Pageable pageable) {
        try {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, -7);
            try {
                fromDate = sdf.parse(_fromDate);
                toDate = sdf.parse(_toDate);
            } catch (Exception ex) {
                toDate = date;
                fromDate = calendar.getTime();
                _toDate = sdf.format(date);
                _fromDate = sdf.format(fromDate);
            }
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> FbGroupPostPage = fbGroupPostService.getPageFbGroupPostByStatusAndDate(fromDate, toDate, null, null, null, null, FbGroupPost.status.PROCESSED.getValue(), _pageable);
            List<FbGroupPostBase> fbGroupPostBaseList = FbGroupPostHelper.parseFbGroupPost(FbGroupPostPage.getContent());
            final Page<FbGroupPostBase> page = new PageImpl<>(fbGroupPostBaseList, pageable, FbGroupPostPage.getTotalElements());
            model.addAttribute("fbGroupPostPage", page);
            model.addAttribute("searchStatus", FbGroupPost.status.PROCESSED.getValue());
            return "FbGroupPost/list";
        } catch ( Exception e) {
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/detail/{id}", method = RequestMethod.GET)
    public String FbGroupPostDetails(Model model, @PathVariable(name = "id") BigInteger id) {
        try {
            List<Object[]> fbGroupPost = fbGroupPostService.getFbGroupPostById(id);
            List<FbGroupPostBase> fbGroupPostBase = FbGroupPostHelper.parseFbGroupPost(fbGroupPost);
            FbGroupPostBase fbGroupPostBase1 = fbGroupPostBase.get(0);
            model.addAttribute("fbGroupPost", fbGroupPostBase1);
            return "FbGroupPost/detail";
        }catch ( Exception e) {
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public String filterFbGroupPost(Model model, @RequestParam(value = "from_date") String _fromDate,
                                    @RequestParam(name = "to_date", required = false) String _toDate,
                                    @RequestParam(name = "group_id", required = false) String groupId,
                                    @RequestParam(name = "group_name", required = false) String groupName,
                                    @RequestParam(name = "job_name", required = false) String jobName,
                                    @RequestParam(name = "job_id", required = false) String jobId,
                                    @RequestParam(name = "location_id", required = false) String locationId,
                                    @RequestParam(name = "location_name", required = false) String locationName,
                                    @RequestParam(name = "searchStatus", required = false) Integer searchStatus,
                                    @RequestParam(name = "post_id", required = false) String postId,
                                    Pageable pageable) {
        try {
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            try {
                fromDate = sdf.parse(_fromDate + " 00:00:01");
                toDate = sdf.parse(_toDate + " 23:59:59");
            } catch (Exception ex) {
                fromDate = toDate = date;
                _fromDate = _toDate = sdf.format(date);
            }
            Long group_id = null;
            Long job_id = null;
            Integer location_id = null;
            Long post_id = null;
            if (!groupId.equals("")) {
                group_id = Long.valueOf(groupId);
            }
            if (!jobId.equals("")) {
                job_id = Long.valueOf(jobId);
            }
            if (!locationId.equals("")) {
                location_id = Integer.valueOf(locationId);
            }
            if (!postId.equals("")) {
                post_id = Long.valueOf(postId);
            }
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> FbGroupPostPage = fbGroupPostService.getPageFbGroupPostByStatusAndDate(fromDate, toDate, post_id, group_id, job_id, location_id, searchStatus, _pageable);
            List<FbGroupPostBase> fbGroupPostBaseList = FbGroupPostHelper.parseFbGroupPost(FbGroupPostPage.getContent());
            final Page<FbGroupPostBase> page = new PageImpl<>(fbGroupPostBaseList, pageable, FbGroupPostPage.getTotalElements());
            model.addAttribute("fbGroupPostPage", page);
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            model.addAttribute("group_name", groupName);
            model.addAttribute("job_name", jobName);
            model.addAttribute("location_name", locationName);
            model.addAttribute("searchStatus", searchStatus);
            model.addAttribute("post_id", postId);
            return "FbGroupPost/list";
        } catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/show/{id}", method = RequestMethod.GET)
    public String showFormEdit(Model model, @PathVariable(name = "id") BigInteger id) {
        try {
            List<Object[]> fbGroupPost = fbGroupPostService.getFbGroupPostById(id);
            List<FbGroupPostBase> fbGroupPostBase = FbGroupPostHelper.parseFbGroupPost(fbGroupPost);
            FbGroupPostBase fbGroupPostBase1 = fbGroupPostBase.get(0);
            model.addAttribute("fbGroupPost", fbGroupPostBase1);
            return "FbGroupPost/update";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/update", method = RequestMethod.GET)
    public String updateStatus(@ModelAttribute("fbGroupPost") FbGroupPostBase fbGroupPostView) {
        try {
            BigInteger id = fbGroupPostView.getId();
            FbGroupPost fbGroupPost = fbGroupPostService.getById(id);
            fbGroupPost.setJobId(fbGroupPostView.getJobId());
            fbGroupPost.setLocationId(fbGroupPostView.getLocationId());
            if (fbGroupPost.getStatusDivisionPartner() == FbGroupPost.statusDivisionPartner.DIVISION.getValue()) {
                PartnerFbGroupPost partnerFbGroupPost = partnerFGPService.getPartnerFGPByFGPId(Long.valueOf(String.valueOf(id)));
                partnerFbGroupPost.setStatus(1);
                partnerFGPService.update(partnerFbGroupPost);
            }
            if (fbGroupPost.getStatus() == 1) {
                // ctv đánh giá hệ thống làm sai
                if (fbGroupPostView.getStatusSystemCheckPartner() == FbGroupPost.statusSystemCheckPartner.CORRECT.getValue()) {
                    // không làm gì cả
                } else {
                    if (!fbGroupPostView.getLocationName().equals("") && !fbGroupPostView.getJobName().equals("") ) {
                        List<BigInteger> listCandidateJobId = candidateJobService.getListCandidateJobByPostId(String.valueOf(fbGroupPost.getFbPostId()));
                        for ( int i = 0; i < listCandidateJobId.size(); i++) {
                            CandidateJob candidateJob = candidateJobService.getById(listCandidateJobId.get(i));
                            candidateJob.setJobId(fbGroupPostView.getJobId());
                            candidateJob.setLocationId(fbGroupPostView.getLocationId());
                            candidateJob.setStatusView(CandidateJob.statusView.ACTIVE.getValue());
                            candidateJobService.update(candidateJob);
                        }
                    } else {
                        List<BigInteger> listCandidateJobId = candidateJobService.getListCandidateJobByPostId(String.valueOf(fbGroupPost.getFbPostId()));
                        for ( int i = 0; i < listCandidateJobId.size(); i++) {
                            CandidateJob candidateJob = candidateJobService.getById(listCandidateJobId.get(i));
                            candidateJob.setJobId(fbGroupPostView.getJobId());
                            candidateJob.setLocationId(fbGroupPostView.getLocationId());
                            candidateJob.setStatusView(CandidateJob.statusView.INACTIVE.getValue());
                            candidateJobService.update(candidateJob);
                        }
                    }
                }
            }
            if (fbGroupPost.getStatus() == 2) {
                if (!fbGroupPostView.getLocationName().equals("") && !fbGroupPostView.getJobName().equals("")) {
                    fbGroupPost.setStatus(1);
                    fbGroupPost.setLastTimeScanCmt(null);
                } else {
                    fbGroupPost.setStatus(3);
                }
            }
            fbGroupPost.setStatusSystemCheckPartner(fbGroupPostView.getStatusSystemCheckPartner());
            fbGroupPost.setStatusDataProcessOfPartner(fbGroupPostView.getStatusDataProcessOfPartner());
            fbGroupPostService.update(fbGroupPost);
            return "redirect:/fb-group-post/show/" + id;
        } catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

}
