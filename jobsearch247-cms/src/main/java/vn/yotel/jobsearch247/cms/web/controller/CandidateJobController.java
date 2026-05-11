package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.cms.helper.CandidateJobHelper;
import vn.yotel.jobsearch247.cms.model.CandidateJobBase;
import vn.yotel.jobsearch247.core.jpa.CandidateJob;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.service.CandidateJobService;
import vn.yotel.jobsearch247.core.service.FbCommentService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;

import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/candidate-job")
@Slf4j
public class CandidateJobController {

    @Autowired
    private CandidateJobService candidateJobService;

    @Autowired
    private FbGroupPostService fbGroupPostService;

    @Autowired
    private FbCommentService fbCommentService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public String candidateJobList(Model model, Pageable pageable) {
        try{
            Date date = new Date();
            SimpleDateFormat sdfNoTime = new SimpleDateFormat("dd/MM/yyyy"); // định dạng ngày tháng năm
            SimpleDateFormat sdfHasTime = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            Calendar calendar = Calendar.getInstance();
            toDate = calendar.getTime();
            String toDateStr = sdfNoTime.format(toDate);
            calendar.add(Calendar.DATE, -7);
            calendar.set(Calendar.HOUR, -12);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            fromDate = calendar.getTime();
            String fromDateStr = sdfNoTime.format(fromDate);
            model.addAttribute("from_date", fromDateStr);
            model.addAttribute("to_date", toDateStr);
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> candidateJobPage = candidateJobService.getPageCandidateJobByFilter(fromDate, toDate, null, null, null, _pageable);
            List<CandidateJobBase> candidateJobBaseList = CandidateJobHelper.parseCandidateJob(candidateJobPage.getContent());
            final Page<CandidateJobBase> page = new PageImpl<>(candidateJobBaseList, pageable, candidateJobPage.getTotalElements());
            model.addAttribute("candidateJobPage", page);
            return "CandidateJob/list";
        } catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public String search(Model model, @RequestParam(value = "from_date", required = false) String _fromDate,
                         @RequestParam(value = "to_date", required = false) String _toDate,
                         @ModelAttribute(name = "fb_post_id") String fbPostId,
                         @ModelAttribute(name = "job_name") String jobName,
                         @ModelAttribute(name = "job_id") String jobId,
                         @ModelAttribute(name = "location_id") String locationId,
                         @ModelAttribute(name = "location_name") String locationName, Pageable pageable) {
        try{
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            try {
                fromDate = sdf.parse(_fromDate + " 00:00:00");
                toDate = sdf.parse(_toDate + " 23:59:59");
            } catch (Exception ex) {
                fromDate = toDate = date;
                _fromDate = _toDate = sdf.format(date);
            }
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            model.addAttribute("fb_post_id", fbPostId);
            model.addAttribute("job_id", jobId);
            model.addAttribute("location_id", locationId);
            model.addAttribute("job_name", jobName);
            model.addAttribute("location_name", locationName);
            Long job_id = null;
            Integer location_id = null;
            if (!jobId.equals("")) {
                job_id = Long.valueOf(jobId);
            }
            if (!locationId.equals("")) {
                location_id = new Integer(locationId);
            }
            if ( fbPostId.equals("")) fbPostId = null;
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> candidateJobPage = candidateJobService.getPageCandidateJobByFilter(fromDate, toDate, fbPostId, job_id, location_id, _pageable);
            List<CandidateJobBase> candidateJobBaseList = CandidateJobHelper.parseCandidateJob(candidateJobPage.getContent());
            final Page<CandidateJobBase> page = new PageImpl<>(candidateJobBaseList, pageable, candidateJobPage.getTotalElements());
            model.addAttribute("candidateJobPage", page);
            return "CandidateJob/list";
        } catch (Exception e) {
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/show/{id}", method = RequestMethod.GET)
    public String showFormUpdate(Model model, @PathVariable(value = "id") Long id, Pageable pageable) {
        try{
            CandidateJob candidateJob = candidateJobService.findOne(id);
            if (candidateJob.getFoundFrom() == 1) {
                String postId = candidateJob.getPostId();
                FbGroupPost fbGroupPost = fbGroupPostService.getByFbGroupId(postId);
                model.addAttribute("fbGroupPost", fbGroupPost);
            }
            if (candidateJob.getFoundFrom() == 2) {
                String cmtId = candidateJob.getCommentId();
                FbComment fbComment = fbCommentService.findOneCmtLv1ByCommentId(cmtId);
                String postId = fbComment.getPostId();
                FbGroupPost fbGroupPost = fbGroupPostService.getByFbGroupId(postId);
                model.addAttribute("fbGroupPost", fbGroupPost);
                model.addAttribute("fbComment", fbComment);
            }
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> candidateJobPage = candidateJobService.getPageCandidateJobById(id, _pageable);
            List<CandidateJobBase> candidateJobBaseList = CandidateJobHelper.parseCandidateJob(candidateJobPage.getContent());
            CandidateJobBase candidateJobBase = candidateJobBaseList.get(0);
            model.addAttribute("candidateJobBase", candidateJobBase);
            return "CandidateJob/update";
        }catch (Exception e) {
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/update", method = RequestMethod.GET)
    public String updateCandidateJob(@ModelAttribute("candidateJobBase") @Valid CandidateJobBase candidateJobBase) {
        try {
            CandidateJob candidateJob = candidateJobService.findOne(candidateJobBase.getId());
            candidateJob.setJobId(candidateJobBase.getJobId() == null ? null : candidateJobBase.getJobId().longValue());
            candidateJob.setLocationId(candidateJobBase.getLocationId());
            if (!candidateJobBase.getJobName().equals("") && !candidateJobBase.getLocationName().equals("")) {
                candidateJob.setStatusView(1);
            } else {
                // 4: dữ liệu k đầy đủ, do ctv check
                candidateJob.setStatusView(0);
            }
            candidateJobService.update(candidateJob);
//        PartnerFbGroupPost partnerFbGroupPost;
//        partnerFbGroupPost = partnerFGPService.getPartnerFGPByCandidateJobId(Long.valueOf(String.valueOf(candidateJobBase.getId())));
//        partnerFbGroupPost.setStatus(1);
//        partnerFGPService.update(partnerFbGroupPost);
            return "redirect:/candidate-job/show/" + candidateJobBase.getId();
        } catch (Exception e){
            log.error("", e);
            return "500";
        }
    }
}
