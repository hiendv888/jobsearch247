package vn.yotel.jobsearch247.cms.web.controller;


import com.google.gson.Gson;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.cms.helper.JobHelper;
import vn.yotel.jobsearch247.cms.model.JobBase;
import vn.yotel.jobsearch247.core.jpa.Job;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.service.CommunicateModuleService;
import vn.yotel.jobsearch247.core.service.JobService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/job")
@Slf4j
public class JobController {

    Gson gson = new Gson();
    ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private JobService jobService;


    @RequestMapping(value = "/list", method = {RequestMethod.GET})
    public String list(Model model, @ModelAttribute("jobSearch") Job jobSearch) {
        try{
            if ( jobSearch == null) {
                jobSearch = new Job();
            }
            List<Job> jobList = jobService.getList(jobSearch.getId(), jobSearch.getStatus());
            model.addAttribute("jobList", jobList);
            model.addAttribute("jobSearch", jobSearch);
            return "Job/list";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @SneakyThrows
    @RequestMapping(value = "/edit/{id}", method = RequestMethod.GET)
    public String editJob(Model model, @PathVariable("id") Long id) {
        try{
            List<Object[]> job = jobService.findJobById(id);
            List<JobBase> jobBase = JobHelper.parseJob(job);
            model.addAttribute("jobEdit", jobBase.get(0));
            return "Job/update";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @SneakyThrows
    @RequestMapping(value = "/listJobTags/{id}", method = {RequestMethod.POST, RequestMethod.GET}, produces = "application/json")
    @ResponseBody
    public List<String> getListJobTags(@PathVariable(name = "id") Long job_id) {
        try{
            Job job = jobService.findOne(job_id);
            List<String> list_jobTags = objectMapper.readValue(job.getRelated_tags(), List.class);
            return list_jobTags;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }

    }

    @RequestMapping(value = "/update", method = RequestMethod.GET)
    public String update(Model model, @ModelAttribute("jobEdit") JobBase jobBase, @RequestParam("listJobTags") String listJobTags) {
        try{
            List<String> listKeyword = new ArrayList<>();
            String[] arrJobTags = listJobTags.split(",");
            for (String eachKeyword : arrJobTags) {
                eachKeyword = eachKeyword.trim();
                listKeyword.add(eachKeyword);
            }
            String jsonString = gson.toJson(listKeyword); // parse ra dạng json.
            Job job = jobService.findOne(jobBase.getId());
            job.setRelated_tags(jsonString);
            job.setName(jobBase.getName());
            job.setInfor(jobBase.getInfor());
            job.setStatus(jobBase.getStatus());
            job.setParentId(jobBase.getParentId());
            jobService.update(job);
            List<Object[]> jobList = jobService.findJobById(jobBase.getId());
            List<JobBase> jobBase1 = JobHelper.parseJob(jobList);
            model.addAttribute("jobEdit", jobBase1.get(0));
            return "Job/update";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/formAdd", method = RequestMethod.GET)
    public String showFormAdd(Model model) {
        try{
            JobBase jobBase = new JobBase();
            model.addAttribute("addJob", jobBase);
            return "Job/newJob";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/add", method = RequestMethod.GET)
    public String addJob(Model model, @ModelAttribute("addJob") JobBase new_job, @RequestParam("listJobTags") String listJobTags) {
        try{
            List<String> listKeyword = new ArrayList<>();
            String[] arrJobTags = listJobTags.split(",");
            for (String eachKeyword : arrJobTags) {
                eachKeyword = eachKeyword.trim();
                listKeyword.add(eachKeyword);
            }
            String jsonString = gson.toJson(listKeyword); // parse ra dạng json.
            Job job = new Job();
            job.setName(new_job.getName());
            job.setParentId(new_job.getParentId());
            job.setStatus(new_job.getStatus());
            job.setInfor(new_job.getInfor());
            job.setRelated_tags(jsonString);
            job.setCreatedTime(new Date());
            jobService.create(job);
            return "redirect:/job/list";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }
    }

    @RequestMapping(value = "/update_state_job", method = RequestMethod.GET)
    @ResponseBody
    public String updateStateJob(@RequestParam("status") Integer status,
                                 @RequestParam("id") Long id
    ) {
        try{
            Job job = jobService.findOne(id);
            job.setStatus(status);
            jobService.update(job);
            return "Success!";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/listJob", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> getListLocationProvince() {
        try{
            List<BaseChoice> baseChoiceList = jobService.getListAllForChoices();
            return baseChoiceList;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }

    }

}
